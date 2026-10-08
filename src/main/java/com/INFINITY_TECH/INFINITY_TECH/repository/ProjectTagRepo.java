package com.INFINITY_TECH.INFINITY_TECH.repository;

import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectTag;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectTagRepo extends JpaRepository<ProjectTag, ProjectTagId> {
}
