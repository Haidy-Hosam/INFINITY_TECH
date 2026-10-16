package com.INFINITY_TECH.INFINITY_TECH.DTOs.Response;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(UUID id,
                              String title,
                              String slug,
                              String description,
                              String thumbnailUrl,
                              String status,
                              int viewsCount,
                              Instant createdAt,
                              Instant updatedAt,
                              CategoryInfo category
) {

    public record CategoryInfo(
            UUID id,
            String name,
            String description
    ){}
    }
