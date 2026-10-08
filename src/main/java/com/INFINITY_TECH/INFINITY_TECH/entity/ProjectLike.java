package com.INFINITY_TECH.INFINITY_TECH.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "project_likes")
@Getter
@Setter
@NoArgsConstructor
public class ProjectLike {
    @EmbeddedId
    private ProjectLikeId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("projectId")
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
//Table LIKE {
//id uuid [pk]
//user_id uuid [ref: > USER.id]
//project_id uuid [ref: > PROJECT.id]
//created_at timestamp
//}