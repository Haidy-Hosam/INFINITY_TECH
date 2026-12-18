package com.INFINITY_TECH.INFINITY_TECH.service.ProjectServices;

import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.io.OutputStream;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
public class ProjectDownloadService {

    private final ProjectRepo projectRepo;
    private final FileStorageService fileStorageService;
    private final PlatformTransactionManager transactionManager;

    private record ProjectDownloadMetadata(
            String title,
            List<ProjectFileMetadata> files
    ) {}

    private record ProjectFileMetadata(
            String relativePath,
            String originalName,
            ProjectFileType fileType
    ) {}

    private record ZipEntrySource(
            Path resolvedPath,
            String entryName
    ) {}

    public record PreparedProjectDownload(
            String zipName,
            List<ZipEntrySource> entries
    ) {}


    public PreparedProjectDownload prepareDownload(UUID projectId) {

        ProjectDownloadMetadata metadata =
                loadDownloadMetadata(projectId);

        List<ZipEntrySource> entries =
                prepareZipEntries(metadata.files());

        String zipName = sanitizeDownloadName(
                metadata.title(),
                "project"
        ) + ".zip";

        return new PreparedProjectDownload(zipName, entries);
    }


    private ProjectDownloadMetadata loadDownloadMetadata(
            UUID projectId
    ) {

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        transactionTemplate.setReadOnly(true);

        return transactionTemplate.execute(transaction -> {

            Project project = projectRepo
                    .findByIdAndStatusAndDeletedAtIsNull(
                            projectId,
                            ProjectStatus.PUBLISHED
                    )
                    .orElseThrow(() ->
                            CustomResponseException.resourceNotFound(
                                    "Project not found"
                            )
                    );

            List<ProjectFileMetadata> files = project.getFiles()
                    .stream()
                    .map(file -> new ProjectFileMetadata(
                            file.getFilePath(),
                            file.getOriginalName(),
                            file.getFileType()
                    ))
                    .toList();

            return new ProjectDownloadMetadata(
                    project.getTitle(),
                    files
            );
        });
    }


    private List<ZipEntrySource> prepareZipEntries(
            List<ProjectFileMetadata> files
    ) {

        if (files.isEmpty()) {
            throw CustomResponseException.resourceNotFound(
                    "No files available for download"
            );
        }

        Set<String> usedEntryNames = new HashSet<>();

        List<ZipEntrySource> entries = new ArrayList<>();

        for (ProjectFileMetadata file : files) {

            Path resolvedPath = fileStorageService
                    .resolveReadableFile(file.relativePath());

            String safeName = sanitizeDownloadName(
                    file.originalName(),
                    "file"
            );

            String folder = switch (file.fileType()) {
                case IMAGE -> "images";
                case STL, PDF -> "files";
            };

            String entryName = generateUniqueEntryName(
                    folder,
                    safeName,
                    usedEntryNames
            );

            entries.add(
                    new ZipEntrySource(resolvedPath, entryName)
            );
        }

        return List.copyOf(entries);
    }


    private String generateUniqueEntryName(
            String folder,
            String fileName,
            Set<String> usedEntryNames
    ) {

        String entryName = folder + "/" + fileName;

        int lastDot = fileName.lastIndexOf('.');

        String baseName = lastDot > 0
                ? fileName.substring(0, lastDot)
                : fileName;

        String extension = lastDot > 0
                ? fileName.substring(lastDot)
                : "";

        int counter = 1;

        while (!usedEntryNames.add(
                entryName.toLowerCase(Locale.ROOT)
        )) {

            entryName = folder + "/"
                    + baseName
                    + " (" + counter + ")"
                    + extension;

            counter++;
        }

        return entryName;
    }


    public void writeZip(
            PreparedProjectDownload download,
            OutputStream outputStream
    ) throws IOException {

        try (ZipOutputStream zip =
                     new ZipOutputStream(outputStream)) {

            for (ZipEntrySource source : download.entries()) {

                zip.putNextEntry(
                        new ZipEntry(source.entryName())
                );

                Files.copy(source.resolvedPath(), zip);

                zip.closeEntry();
            }
        }
    }


    private String sanitizeDownloadName(
            String name,
            String fallback
    ) {

        if (name == null || name.isBlank()) {
            return fallback;
        }

        String safeName = name
                .replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_")
                .strip()
                .replaceAll("^[. ]+|[. ]+$", "");

        if (safeName.isBlank()) {
            return fallback;
        }

        if (safeName.length() > 100) {

            int lastDot = safeName.lastIndexOf('.');

            if (lastDot > 0
                    && safeName.length() - lastDot <= 10) {

                String extension = safeName.substring(lastDot);

                safeName = safeName.substring(
                        0,
                        100 - extension.length()
                ) + extension;

            } else {
                safeName = safeName.substring(0, 100);
            }
        }

        safeName = safeName.replaceAll("[. ]+$", "");

        if (safeName.isBlank()) {
            return fallback;
        }

        // Prevent Windows reserved file names
        if (safeName.matches(
                "(?i)^(CON|PRN|AUX|NUL|COM[1-9¹²³]|LPT[1-9¹²³])\\s*(\\..*)?$"
        )) {
            safeName = "_" + safeName;
        }

        return safeName;
    }
}