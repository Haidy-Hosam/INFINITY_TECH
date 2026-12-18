package com.INFINITY_TECH.INFINITY_TECH.service.ProjectServices;

import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectCleanupService {

    private final ProjectRepo projectRepo;
    private final FileStorageService fileStorageService;
    private final PlatformTransactionManager transactionManager;

    @Scheduled(cron = "0 0 * * * *")
    public void cleanupDeletedProjects() {
        Instant cutoff = Instant.now()
                .minus(30, ChronoUnit.DAYS);

        List<UUID> projectIds = projectRepo.findExpiredDeletedProjectIds(cutoff);

        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

        transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        for (UUID projectId : projectIds) {
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    deleteExpiredProject(projectId, cutoff);
                }
                );

            } catch (Exception e) {
                log.error(
                        "Cleanup failed for project: {}",
                        projectId,
                        e
                );
            }
        }
    }

    private void deleteExpiredProject(UUID projectId, Instant cutoff) {
        Project project = projectRepo.findExpiredProjectForUpdate(projectId, cutoff).orElse(null);

        if (project == null) {
            return;
        }

        List<String> filePaths = project.getFiles()
                .stream()
                .map(ProjectFile::getFilePath)
                .toList();

        project.setThumbnailFile(null);

        projectRepo.flush();

        projectRepo.delete(project);

        projectRepo.flush();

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