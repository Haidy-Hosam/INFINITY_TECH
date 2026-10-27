package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CreateProjectRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectDetailResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectFileResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.mapper.ProjectFileMapper;
import com.INFINITY_TECH.INFINITY_TECH.mapper.ProjectMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.*;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.Instant;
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

    @Transactional
    public Page<ProjectResponse> allProjects(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return projectRepo.findByStatusAndDeletedAtIsNull(ProjectStatus.PUBLISHED, pageable)
                .map(projectMapper::toResponse);
    }

    @Transactional
    public ProjectDetailResponse getOneProjects(UUID projectId, UUID userId, UUID visitorId) {
        Project project = projectRepo.findById(projectId)
                .filter(p ->
                        p.getStatus() == ProjectStatus.PUBLISHED
                                && p.getDeletedAt() == null
                )
                .orElseThrow(() ->
                        CustomResponseException.resourceNotFound(
                                "No Project Found"
                        )
                );
        int inserted;
        if (userId != null) {
            inserted = projectViewRepo.recordUserView(
                    UUID.randomUUID(),
                    projectId,
                    userId,
                    Instant.now());
        } else {
            inserted = projectViewRepo.recordVisitorView(
                    UUID.randomUUID(),
                    projectId,
                    visitorId,
                    Instant.now()
            );
        }
        if (inserted == 1) {
            int updated = projectRepo.incrementViewsCount(
                    projectId,
                    ProjectStatus.PUBLISHED
            );

            if (updated == 0) {
                throw CustomResponseException.resourceNotFound(
                        "No Project Found"
                );
            }
        }
        entityManager.refresh(project);
        return projectMapper.toDetailResponse(project);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getMyProjects(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return projectRepo.getMyProjects(userId, pageable)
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
    public void changeProjectStatus(UUID userId, UUID projectId) {
        Project project = projectRepo.getOneFromMyProjects(userId, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));
        if (project.getStatus() != ProjectStatus.DRAFT) {
            throw CustomResponseException.badRequest(
                    "Only draft projects can be published"
            );
        }
        boolean exists = projectFileRepo.existsByProjectIdAndFileType(
                projectId,
                ProjectFileType.STL
        );

        if (!exists) {
            throw CustomResponseException.badRequest(
                    "You must upload at least one STL file to publish the project"
            );
        }
        project.setStatus(ProjectStatus.PUBLISHED);
        projectRepo.save(project);
    }
}