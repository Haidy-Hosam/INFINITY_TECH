package com.INFINITY_TECH.INFINITY_TECH.DTOs.Request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateProfileRequestDTO(
        @Size(min = 5, max = 50, message = "Username must be between 5 and 50 characters")
        String displayUsername,

        @Size(max = 500, message = "Bio must not exceed 500 characters")
        String bio,

        @Valid
        @Size(max = 10, message = "You can add up to 10 links")
        List<UserLinkRequestDTO> links
) {
    public UpdateProfileRequestDTO {
        if (displayUsername != null) displayUsername = displayUsername.trim();
        if (bio != null) bio = bio.trim();
    }
}