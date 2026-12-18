
package com.INFINITY_TECH.INFINITY_TECH.service.ProjectServices;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectFileResponse;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse.ErrorItem;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectBatchUploadService {

    private final ProjectFileService projectFileService;
    private final ProjectRepo projectRepo;
    private static final int MAX_FILES_PER_REQUEST = 10;

    public GlobalResponse<List<ProjectFileResponse>> uploadFiles(
            UUID userId, UUID projectId, List<MultipartFile> files)
    {
        if (files == null || files.isEmpty() || files.size() > MAX_FILES_PER_REQUEST) {
            throw CustomResponseException.badRequest(
                    "Upload between 1 and " + MAX_FILES_PER_REQUEST + " files per request");
        }
        projectRepo.getOneFromMyProjects(userId, projectId)
                .orElseThrow(() ->
                        CustomResponseException.resourceNotFound(
                                "No Project Found"
                        )
                );

        List<ProjectFileResponse> successful =
                new ArrayList<>();

        List<ErrorItem> failed =
                new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                ProjectFileResponse response =
                        projectFileService.upload(
                                userId,
                                projectId,
                                file
                        );

                successful.add(response);

            } catch (CustomResponseException e) {
                failed.add(new ErrorItem(
                        safeFileName(file) + ": " + e.getMessage()
                ));

            } catch (RuntimeException e) {
                log.error("Upload failed for {}", safeFileName(file), e);
                failed.add(new ErrorItem(
                        safeFileName(file) + ": Upload failed"
                ));
            }
        }

        // All files succeeded
        if (failed.isEmpty()) {
            return new GlobalResponse<>(successful);
        }

        // All files failed
        if (successful.isEmpty()) {
            return new GlobalResponse<List<ProjectFileResponse>>(
                    failed
            );
        }

        // Partial success
        return new GlobalResponse<>(successful, failed);
    }

    private String safeFileName(MultipartFile file) {
        if (file == null) {
            return "Unknown file";
        }

        String name = file.getOriginalFilename();

        if (name == null || name.isBlank()) {
            return "Unnamed file";
        }
        name = name.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1);

        return name.length() > 200
                ? name.substring(0, 200)
                : name;
    }
}