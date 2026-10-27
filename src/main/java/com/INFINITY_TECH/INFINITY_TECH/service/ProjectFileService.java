package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectFileResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import com.INFINITY_TECH.INFINITY_TECH.mapper.ProjectFileMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.*;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectFileService {
    private final ProjectRepo projectRepo;
    private final ProjectFileMapper projectfileMapper;
    private final ProjectFileRepo projectFileRepo;
    private final FileStorageService fileStorageService;
    private final FileHashService fileHashService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public static String buildFileUrl(UUID fileId) {
        return "/projects/files/" + fileId;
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

        FileStorageService.StoredFile stored = fileStorageService.store(file, type);

        try {
            ProjectFile projectFile = projectfileMapper.toEntity(project, stored);
            projectFile.setFileHash(fileHash);

            projectFileRepo.saveAndFlush(projectFile);
            if (stored.type() == ProjectFileType.IMAGE
                    && project.getThumbnailUrl() == null) {

                project.setThumbnailUrl(buildFileUrl(projectFile.getId()));
            }

            return projectfileMapper.toResponse(projectFile);

        } catch (RuntimeException e) {
            fileStorageService.deleteQuietly(stored.relativePath());
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> getFile(UUID fileId, UUID currentUserId) {
        ProjectFile projectFile = projectFileRepo.findById(fileId)
                .orElseThrow(() ->
                        CustomResponseException.resourceNotFound("File not found")
                );
        Project project = projectFile.getProject();
        boolean isOwner = currentUserId != null
                && project.getUser().getId().equals(currentUserId);
        boolean isPublished = project.getStatus() == ProjectStatus.PUBLISHED;

        if (project.getDeletedAt() != null || (!isPublished && !isOwner)) {
            throw CustomResponseException.resourceNotFound("File not found");
        }
        Path root = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path filePath = root.resolve(projectFile.getFilePath())
                .normalize();

        if (!filePath.startsWith(root)) {
            throw CustomResponseException.badRequest(
                    "Invalid file path"
            );
        }

        if (!Files.isRegularFile(filePath)) {
            throw CustomResponseException.resourceNotFound(
                    "File not found on server"
            );
        }

        Resource resource = new FileSystemResource(filePath);

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

        try {
            String contentType = Files.probeContentType(filePath);

            if (contentType != null) {
                mediaType = MediaType.parseMediaType(contentType);
            }
        } catch (IOException e) {
            log.warn("Could not determine content type for file: {}", filePath, e);

        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(projectFile.getOriginalName())
                                .build()
                                .toString()
                )
                .body(resource);
    }
}
