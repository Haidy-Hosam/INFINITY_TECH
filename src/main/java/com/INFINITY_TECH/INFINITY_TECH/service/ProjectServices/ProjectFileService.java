package com.INFINITY_TECH.INFINITY_TECH.service.ProjectServices;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectFileResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import com.INFINITY_TECH.INFINITY_TECH.mapper.ProjectFileMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.*;
import com.INFINITY_TECH.INFINITY_TECH.shared.FileUrlBuilder;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectFileService {
    private final ProjectRepo projectRepo;
    private final ProjectFileMapper projectfileMapper;
    private final ProjectFileRepo projectFileRepo;
    private final FileStorageService fileStorageService;
    private final FileHashService fileHashService;
    private final FileUrlBuilder fileUrlBuilder;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Transactional
    public ProjectFileResponse upload(UUID userId, UUID projectId, MultipartFile file) {
        System.out.println("Authenticated userId: " + userId);
        System.out.println("Requested projectId: " + projectId);
        Project project = projectRepo.getOneFromMyProjects(userId, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));

        ProjectFileType type = fileStorageService.validate(file);
        String fileHash = fileHashService.calculateSha256(file);

//        boolean alreadyExists =
//                projectFileRepo.existsByProject_IdAndFileHash(
//                        projectId,
//                        fileHash
//                );
//
//        if (alreadyExists) {
//            throw new CustomResponseException(
//                    "This file has already been uploaded to this project",
//                    HttpStatus.CONFLICT
//            );
//        }

        Optional<ProjectFile> existing =
                projectFileRepo.findByProject_IdAndFileHash(projectId, fileHash);

        if (existing.isPresent()) {
            return projectfileMapper.toResponse(existing.get());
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

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager
                    .registerSynchronization(
                            new TransactionSynchronization() {
                                @Override
                                public void afterCompletion(int status) {
                                    if (status != STATUS_COMMITTED) {
                                        fileStorageService.deleteQuietly(
                                                stored.relativePath()
                                        );
                                    }
                                }
                            }
                    );
        }
        try {
            ProjectFile projectFile = projectfileMapper.toEntity(project, stored);
            projectFile.setFileHash(fileHash);

            projectFileRepo.saveAndFlush(projectFile);
            if (projectFile.getFileType() == ProjectFileType.IMAGE
                    && project.getThumbnailFile() == null) {

                project.setThumbnailFile(projectFile);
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

        boolean isPublic =
                project.getStatus() == ProjectStatus.PUBLISHED
                        && project.getDeletedAt() == null;

        if (!isPublic && !isOwner) {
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
        MediaType mediaType = MediaType.parseMediaType(projectFile.getMimeType());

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

    @Transactional
    public void deleteProjectFile(UUID id, UUID projectId , UUID fileId) {
        Project project = projectRepo.getOneFromMyProjects(id, projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No Project Found"));

        ProjectFile projectFile = projectFileRepo.findByIdAndProject_Id(fileId , projectId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("No File Found"));
        if (project.getThumbnailFile() != null
                && project.getThumbnailFile().getId()
                .equals(projectFile.getId())) {

            project.setThumbnailFile(null);
        }
        projectFileRepo.delete(projectFile);
        String filePath = projectFile.getFilePath();

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        fileStorageService.deleteQuietly(filePath);
                    }
                }
        );
    }
}
