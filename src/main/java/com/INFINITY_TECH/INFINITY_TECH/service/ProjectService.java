package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.PaginatedResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.mapper.ProjectMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectViewRepo;
import com.INFINITY_TECH.INFINITY_TECH.shared.CustomResponseException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;


@RequiredArgsConstructor
@Service
public class ProjectService {
    private final ProjectRepo projectRepo;
    private final ProjectViewRepo projectViewRepo;
    private final EntityManager entityManager;
    private final ProjectMapper projectMapper;

    @Transactional
    public Page<Project> allProjects(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return projectRepo.findAll(pageable);
    }

    @Transactional
    public ProjectResponse getOneProjects(UUID projectId, UUID userId, UUID visitorId) {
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

        ProjectResponse.CategoryInfo categoryInfo = null;

        if (project.getCategory() != null) {
            categoryInfo = new ProjectResponse.CategoryInfo(
                    project.getCategory().getId(),
                    project.getCategory().getName(),
                    project.getCategory().getDescription()
            );
        }

        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getSlug(),
                project.getDescription(),
                project.getThumbnailUrl(),
                project.getStatus().name(),
                project.getViewsCount(),
                project.getCreatedAt(),
                project.getUpdatedAt(),
                categoryInfo
        );
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getMyProjects(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return projectRepo.getMyProjects(userId, pageable)
                .map(projectMapper::toResponse);
    }

    @Transactional
    public ProjectResponse getOneFromMyProjects(UUID userId, UUID projectId) {

        Project project = projectRepo.getOneFromMyProjects(userId , projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));
        return projectMapper.toResponse(project);
    }
}