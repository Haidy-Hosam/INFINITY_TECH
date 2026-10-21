package com.INFINITY_TECH.INFINITY_TECH.repository;

import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface ProjectViewRepo extends JpaRepository<ProjectView , UUID> {
    @Modifying
    @Query(value = """
        INSERT INTO project_views
            (id, project_id, user_id , visitor_id, viewed_at)
        VALUES
            (:viewId, :projectId, :userId, NULL, :viewedAt)
        ON CONFLICT (project_id, user_id)
        WHERE user_id IS NOT NULL
        DO NOTHING
        """, nativeQuery = true)
    int recordUserView(
            @Param("viewId") UUID viewId,
            @Param("projectId") UUID projectId,
            @Param("userId") UUID userId,
            @Param("viewedAt") Instant viewedAt
    );


    @Modifying
    @Query(value = """
        INSERT INTO project_views
            (id, project_id, user_id , visitor_id, viewed_at)
        VALUES
            (:viewId, :projectId , NULL, :visitorId, :viewedAt) /*N.SQL*/
        ON CONFLICT (project_id, visitor_id)
        WHERE visitor_id IS NOT NULL
        DO NOTHING
        """, nativeQuery = true)
    int recordVisitorView(
            @Param("viewId") UUID viewId,
            @Param("projectId") UUID projectId,
            @Param("visitorId") UUID visitorId, // *N.SQL*  -   *N.JAVA* //
            @Param("viewedAt") Instant viewedAt
    );
}
