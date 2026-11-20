package com.INFINITY_TECH.INFINITY_TECH.repository;

import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepo extends JpaRepository<Project, UUID> ,
        JpaSpecificationExecutor<Project> {

    @Override
    @EntityGraph(attributePaths = {"category", "user"})
    Page<Project> findAll(Specification<Project> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "user"})
    Page<Project> findByUserIdAndCategoryIdAndDeletedAtIsNull(
            UUID userId,
            UUID categoryId,
            Pageable pageable
    );
    @Modifying
    @Query("""
            UPDATE Project p
            SET p.viewsCount = p.viewsCount + 1
            WHERE p.id = :id
              AND p.status = :status
              AND p.deletedAt IS NULL
            """)
    int incrementViewsCount(
            @Param("id") UUID id,
            @Param("status") ProjectStatus status
    );

    @EntityGraph(attributePaths = {"category", "user"})
    @Query("""
            SELECT p FROM Project p
            WHERE p.user.id = :user_id
            AND p.deletedAt IS NULL
            """)
    Page<Project> getMyProjects(
            @Param("user_id") UUID userId,
            Pageable pageable
    );


    @Query("""
            SELECT p FROM Project p
            WHERE p.user.id = :user_id
            AND p.id = :project_id
            AND p.deletedAt IS NULL
            """)
    Optional<Project> getOneFromMyProjects(
            @Param("user_id") UUID userId,
            @Param("project_id") UUID projectId
    );

    long countByUserIdAndDeletedAtIsNull(UUID userId);
    @Query("""
    SELECT COALESCE(SUM(p.viewsCount), 0)
    FROM Project p
    WHERE p.user.id = :userId
      AND p.deletedAt IS NULL
""")
    long sumViewsByUserId(@Param("userId") UUID userId);}
