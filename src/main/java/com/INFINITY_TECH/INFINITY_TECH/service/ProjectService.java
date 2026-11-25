package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CreateProjectRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.UpdateProjectRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectDetailResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import com.INFINITY_TECH.INFINITY_TECH.mapper.ProjectMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.*;
import com.INFINITY_TECH.INFINITY_TECH.shared.FileUrlBuilder;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import com.INFINITY_TECH.INFINITY_TECH.specification.ProjectSpecs;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.UUID;


@RequiredArgsConstructor
@Service
public class ProjectService {
    private final ProjectRepo projectRepo;
    private final ProjectViewRepo projectViewRepo;
    private final EntityManager entityManager;
    private final ProjectMapper projectMapper;
    private final ProjectFileRepo projectFileRepo;
    private final CategoryRepo categoryRepo;
    private final UserRepo userRepo;
    private final FileUrlBuilder fileUrlBuilder;

    @Transactional
    public Page<ProjectResponse> allProjects(int page, int size, String sort, UUID categoryId, String search) {
        Sort sortBy = switch (sort.toLowerCase()) {
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "most_viewed" -> Sort.by(Sort.Direction.DESC, "viewsCount");
            default -> throw CustomResponseException.badRequest("Invalid sort. Allowed: newest, oldest, most-viewed");
        };
        Specification<Project> spec = ProjectSpecs.published();
        if (categoryId != null) {
            spec = spec.and(ProjectSpecs.inCategory(categoryId));
        }
        if (search != null && !search.isBlank()) {
            spec = spec.and(ProjectSpecs.matchesSearch(search));
        }
        Pageable pageable = PageRequest.of(page, size, sortBy.and(Sort.by("id")));
        return projectRepo.findAll(spec, pageable).map(projectMapper::toResponse);
    }

    @Transactional
    public ProjectDetailResponse getOneProject(UUID projectId, UUID userId, UUID visitorId) {
        Project project = projectRepo.findById(projectId)
                .filter(p -> p.getDeletedAt() == null)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));

        boolean isOwner = userId != null && project.getUser().getId().equals(userId);
        boolean isPublished = project.getStatus() == ProjectStatus.PUBLISHED;

        if (!isPublished && !isOwner) {
            throw CustomResponseException.resourceNotFound("No Project Found");
        }

        if (isPublished) {
            int inserted;
            if (userId != null) {
                inserted = projectViewRepo.recordUserView(UUID.randomUUID(), projectId, userId, Instant.now());
            } else {
                inserted = projectViewRepo.recordVisitorView(UUID.randomUUID(), projectId, visitorId, Instant.now());
            }
            if (inserted == 1) {
                int updated = projectRepo.incrementViewsCount(projectId, ProjectStatus.PUBLISHED);
                if (updated == 0) {
                    throw CustomResponseException.resourceNotFound("No Project Found");
                }
                entityManager.refresh(project);
            }
        }
        return projectMapper.toDetailResponse(project);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getMyProjects(
            UUID userId, int page, int size, String sort, UUID categoryId, String search, ProjectStatus status
    ) {
        Sort sortBy = switch (sort) {
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "most_viewed" -> Sort.by(Sort.Direction.DESC, "viewsCount");
            default -> throw CustomResponseException.badRequest("Invalid sort. Allowed: newest, oldest, most-viewed");
        };
        Specification<Project> spec =
                ProjectSpecs.ownedBy(userId)
                        .and(ProjectSpecs.notDeleted());
        if (categoryId != null) {
            spec = spec.and(
                    ProjectSpecs.inCategory(categoryId)
            );
        }
        if (search != null && !search.isBlank()) {
            spec = spec.and(
                    ProjectSpecs.matchesSearch(search)
            );
        }
        if (status != null) {
            spec = spec.and(ProjectSpecs.hasStatus(status));
        }
        Pageable pageable = PageRequest.of(page, size, sortBy.and(Sort.by("id")));
        return projectRepo.findAll(spec, pageable)
                .map(projectMapper::toResponse);
    }

    @Transactional
    public ProjectDetailResponse getOneFromMyProjects(UUID userId, UUID projectId) {
        Project project = projectRepo.getOneFromMyProjects(userId, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));
        return projectMapper.toDetailResponse(project);
    }

    @Transactional
    public ProjectResponse addMainDataProject(UUID userId, CreateProjectRequest request) {
        Category category = categoryRepo.findById(request.categoryId())
                .orElseThrow(() -> CustomResponseException.badRequest("Category not found"));

        Project project = projectMapper.toEntity(request);
        project.setUser(userRepo.getReferenceById(userId));
        project.setCategory(category);
        project.setSlug(generateSlug(request.title()));
        project.setStatus(ProjectStatus.DRAFT);

        return projectMapper.toResponse(projectRepo.save(project));
    }

    private String generateSlug(String title) {
        String base = Normalizer.normalize(title, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isBlank()) base = "project";
        return base + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Transactional
    public void changeProjectStatus(UUID userId, UUID projectId, ProjectStatus status) {
        Project project = projectRepo.getOneFromMyProjects(userId, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));
        if (status == null) {
            throw CustomResponseException.badRequest(
                    "Project status is required"
            );
        }
        if (project.getStatus() == status) {
            return;
        }
        if (status == ProjectStatus.PUBLISHED) {
            boolean hasStl =
                    projectFileRepo.existsByProjectIdAndFileType(
                            projectId,
                            ProjectFileType.STL
                    );

            boolean hasImage =
                    projectFileRepo.existsByProjectIdAndFileType(
                            projectId,
                            ProjectFileType.IMAGE
                    );

            if (!hasStl && !hasImage) {
                throw CustomResponseException.badRequest(
                        "You must upload at least one STL file and one image to publish the project"
                );
            }

            if (!hasStl) {
                throw CustomResponseException.badRequest(
                        "You must upload at least one STL file to publish the project"
                );
            }

            if (!hasImage) {
                throw CustomResponseException.badRequest(
                        "You must upload at least one image to publish the project"
                );
            }

        } else if (status != ProjectStatus.DRAFT) {
            throw CustomResponseException.badRequest(
                    "Unsupported project status"
            );
        }
        project.setStatus(status);
        projectRepo.save(project);
    }

    @Transactional
    public ProjectDetailResponse editProject(UUID id, UUID projectId, UpdateProjectRequestDTO updateRequest) {
        Project project = projectRepo.getOneFromMyProjects(id, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));

        if (updateRequest.title() == null && updateRequest.description() == null
                && updateRequest.categoryId() == null
                && updateRequest.thumbnailFileId() == null) {
            throw CustomResponseException.badRequest("No fields to update");
        }

        if (updateRequest.title() != null) {
            project.setTitle(updateRequest.title());
        }
        if (updateRequest.description() != null) {
            project.setDescription(updateRequest.description());
        }
        if (updateRequest.categoryId() != null) {
            Category category = categoryRepo.findById(updateRequest.categoryId())
                    .orElseThrow(() -> CustomResponseException.badRequest("Category not found"));
            project.setCategory(category);
        }
        if (updateRequest.thumbnailFileId() != null) {
            ProjectFile image = project.getFiles().stream()
                    .filter(f -> f.getId().equals(updateRequest.thumbnailFileId())
                            && f.getFileType() == ProjectFileType.IMAGE)
                    .findFirst()
                    .orElseThrow(() -> CustomResponseException.badRequest(
                            "Thumbnail must be an image uploaded to this project"));
            project.setThumbnailUrl(fileUrlBuilder.buildFileUrl(image.getId()));
        }
        return projectMapper.toDetailResponse(project);
    }

    @Transactional
    public void deleteProject(UUID id, UUID projectId) {
        Project project = projectRepo.getOneFromMyProjects(id, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));
        project.setDeletedAt(Instant.now());
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getDeletedProjects(UUID userId, int page, int size) {
        Instant cutoff = Instant.now()
                .minus(30, ChronoUnit.DAYS);
        return projectRepo.getDeletedProjects(userId, cutoff, PageRequest.of(page, size))
                .map(projectMapper::toResponse);
    }

    @Transactional
    public void restoreProject(UUID userId, UUID projectId) {

        Project project = projectRepo
                .findDeletedProject(userId, projectId)
                .orElseThrow(() ->
                        CustomResponseException.resourceNotFound(
                                "No Deleted Project Found"
                        )
                );

        Instant cutoff = Instant.now()
                .minus(30, ChronoUnit.DAYS);

        if (!project.getDeletedAt().isAfter(cutoff)) {
            throw CustomResponseException.badRequest(
                    "The project recovery period has expired"
            );
        }

        project.setDeletedAt(null);
    }
}