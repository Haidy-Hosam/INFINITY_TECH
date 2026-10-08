package com.INFINITY_TECH.INFINITY_TECH.repository;

import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectLike;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectLikeRepo extends JpaRepository<ProjectLike, ProjectLikeId> {
}
