package com.INFINITY_TECH.INFINITY_TECH.DTOs.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record UserLinkRequestDTO(
        @NotBlank(message = "Platform is required")
        @Size(max = 50, message = "Platform must not exceed 50 characters")
        String platform,

        @NotBlank(message = "URL is required")
        @Size(max = 500, message = "URL must not exceed 500 characters")
        @Pattern(regexp = "^https?://\\S+$", message = "URL must start with http:// or https://")
        String url
) {
    public UserLinkRequestDTO {
        if (platform != null) platform = platform.trim();
        if (url != null) url = url.trim();
    }
}