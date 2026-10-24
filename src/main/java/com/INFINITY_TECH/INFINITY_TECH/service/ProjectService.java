package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectFileResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import com.INFINITY_TECH.INFINITY_TECH.mapper.ProjectFileMapper;
import com.INFINITY_TECH.INFINITY_TECH.mapper.ProjectMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectFileRepo;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectViewRepo;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.UUID;


@RequiredArgsConstructor
@Service
public class ProjectService {
    private final ProjectRepo projectRepo;
    private final ProjectViewRepo projectViewRepo;
    private final EntityManager entityManager;
    private final ProjectMapper projectMapper;
    private final ProjectFileMapper projectfileMapper;
    private final ProjectFileRepo projectFileRepo;
    private final FileStorageService fileStorageService;
    private final FileHashService fileHashService;


    @Transactional
    public Page<ProjectResponse> allProjects(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return projectRepo.findAll(pageable)
                .map(projectMapper::toResponse);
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
        return projectMapper.toResponse(project);
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> getMyProjects(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return projectRepo.getMyProjects(userId, pageable)
                .map(projectMapper::toResponse);
    }

    @Transactional
    public ProjectResponse getOneFromMyProjects(UUID userId, UUID projectId) {
        Project project = projectRepo.getOneFromMyProjects(userId, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));
        return projectMapper.toResponse(project);
    }


    @Transactional
    public ProjectFileResponse upload(UUID userId, UUID projectId, MultipartFile file) {
        Project project = projectRepo.getOneFromMyProjects(userId, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));

        ProjectFileType type = fileStorageService.validate(file);
        String fileHash = fileHashService.calculateSha256(file);

        boolean alreadyExists =
                projectFileRepo.existsByProject_IdAndFileHash(
                        projectId,
                        fileHash
                );

        if (alreadyExists) {
            throw new CustomResponseException(
                    "This file has already been uploaded to this project",
                    HttpStatus.CONFLICT
            );
        }
        long count = projectFileRepo.countByProjectIdAndFileType(
                projectId,
                type
        );
        if (count >= type.getMaxPerProject()) {
            throw CustomResponseException.badRequest(
                    "Maximum " + type.getMaxPerProject()
                            + " " + type + " files per project"
            );
        }

        FileStorageService.StoredFile stored = fileStorageService.store(file);

        try {
            ProjectFile projectFile = projectfileMapper.toEntity(project, stored);
            projectFile.setFileHash(fileHash);

            projectFile = projectFileRepo.save(projectFile);

            if (stored.type() == ProjectFileType.IMAGE
                    && project.getThumbnailUrl() == null) {

                project.setThumbnailUrl("/files/" + projectFile.getId());
            }

            return projectfileMapper.toResponse(projectFile);

        } catch (RuntimeException e) {
            fileStorageService.deleteQuietly(stored.relativePath());
            throw e;
        }
    }
}