package com.INFINITY_TECH.INFINITY_TECH.DTOs.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateProjectRequestDTO(
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        String description,

        UUID categoryId,

        UUID thumbnailFileId
) {
    public UpdateProjectRequestDTO {
        if (title != null) title = title.trim();
    }
}