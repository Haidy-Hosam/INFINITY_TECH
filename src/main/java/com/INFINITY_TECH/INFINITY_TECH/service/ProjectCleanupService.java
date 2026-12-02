package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectCleanupService {

    private final ProjectRepo projectRepo;
    private final FileStorageService fileStorageService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanupDeletedProjects() {

        Instant cutoff = Instant.now()
                .minus(30, ChronoUnit.DAYS);

        List<Project> projects =
                projectRepo.findExpiredDeletedProjects(cutoff);

        for (Project project : projects) {
            List<String> filePaths = project.getFiles()
                    .stream()
                    .map(ProjectFile::getFilePath)
                    .toList();

            project.setThumbnailFile(null);

            projectRepo.flush();

            projectRepo.delete(project);

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            filePaths.forEach(
                                    fileStorageService::deleteQuietly
                            );
                        }
                    }
            );
        }
    }
}