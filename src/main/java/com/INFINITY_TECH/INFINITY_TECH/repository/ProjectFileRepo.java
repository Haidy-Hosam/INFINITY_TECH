package com.INFINITY_TECH.INFINITY_TECH.repository;

import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectFileRepo extends JpaRepository<ProjectFile, UUID> {
    long countByProjectIdAndFileType(UUID projectId, ProjectFileType fileType);
    boolean existsByProject_IdAndFileHash(
            UUID projectId,
            String fileHash
    );
    boolean existsByProjectIdAndFileType(
            UUID projectId,
            ProjectFileType type
    );
    Optional<ProjectFile> findByIdAndProject_Id(
            UUID fileId,
            UUID projectId
    );
    Optional<ProjectFile> findByProject_IdAndFileHash(UUID projectId, String fileHash);
}