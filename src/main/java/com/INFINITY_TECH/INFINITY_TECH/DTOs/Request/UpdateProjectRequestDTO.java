package com.INFINITY_TECH.INFINITY_TECH.DTOs.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateProjectRequestDTO(
        @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
        String title,

        @Size(min = 1, message = "Description must not be empty")
        String description,

        UUID categoryId,

        UUID thumbnailFileId
) {
    public UpdateProjectRequestDTO {
        if (title != null) title = title.trim();
        if (description != null) description = description.trim();
    }
}