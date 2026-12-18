package com.INFINITY_TECH.INFINITY_TECH.DTOs.Response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectDetailResponse(
        UUID id,
        String title,
        String slug,
        String description,
        String thumbnailUrl,
        String status,
        int viewsCount,
        long likesCount,
        Instant createdAt,
        Instant updatedAt,
        ProjectResponse.UserInfo user,
        CategoryResponseDTO category,
        List<ProjectFileResponse> files
) {}