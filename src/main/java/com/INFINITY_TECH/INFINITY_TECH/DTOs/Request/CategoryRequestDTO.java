package com.INFINITY_TECH.INFINITY_TECH.DTOs.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequestDTO(
        @NotBlank
        @Size(min = 1 , max = 100)
        String name,

        String description

) {
}
