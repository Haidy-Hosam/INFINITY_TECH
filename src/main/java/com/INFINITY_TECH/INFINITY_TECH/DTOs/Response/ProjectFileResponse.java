package com.INFINITY_TECH.INFINITY_TECH.DTOs.Response;

import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectFileType;

import java.time.Instant;
import java.util.UUID;

public record ProjectFileResponse(
        UUID id,
        String originalName,
        ProjectFileType fileType,
        String mimeType,
        long size,
        String url,
        Instant createdAt
) {}