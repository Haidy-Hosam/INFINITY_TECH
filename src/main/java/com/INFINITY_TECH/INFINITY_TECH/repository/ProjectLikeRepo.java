package com.INFINITY_TECH.INFINITY_TECH.repository;

import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectLike;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProjectLikeRepo extends JpaRepository<ProjectLike, ProjectLikeId> {
    boolean existsByUser_IdAndProject_Id(UUID userId, UUID projectId);
    long countByProject_Id(UUID projectId);
    void deleteByUser_IdAndProject_Id(UUID userId, UUID projectId);
}
