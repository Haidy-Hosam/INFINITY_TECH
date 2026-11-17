package com.INFINITY_TECH.INFINITY_TECH.specification;

import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class ProjectSpecs {
    private ProjectSpecs() {}

    public static Specification<Project> published() {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("status"), ProjectStatus.PUBLISHED),
                cb.isNull(root.get("deletedAt")));
    }
    public static Specification<Project> inCategory(UUID categoryId) {
        return (root, query, cb) ->
                cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Project> matchesSearch(String search) {
        return (root, query, cb) -> {
            Predicate all = cb.conjunction();
            String[] words = search.trim().toLowerCase().split("\\s+");
            for (String word : words) {
                String pattern = "%" + escapeLike(word) + "%";
                all = cb.and(all, cb.or(
                        cb.like(cb.lower(root.get("title")), pattern, '\\'),
                        cb.like(cb.lower(root.get("description")), pattern, '\\')
                ));
            }
            return all;
        };
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }


    public static Specification<Project> ownedBy(UUID userId) {
        return (root, query, cb) ->
                cb.equal(
                        root.get("user").get("id"),
                        userId
                );
    }
    public static Specification<Project> notDeleted() {
        return (root, query, cb) ->
                cb.isNull(root.get("deletedAt"));
    }
    public static Specification<Project> hasStatus(ProjectStatus status) {
        return (root, query, cb) ->
                cb.equal(root.get("status"), status);
    }
}

