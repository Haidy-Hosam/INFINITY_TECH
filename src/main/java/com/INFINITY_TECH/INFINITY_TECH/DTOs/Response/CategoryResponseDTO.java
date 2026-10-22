package com.INFINITY_TECH.INFINITY_TECH.DTOs.Response;

import java.util.UUID;

public record CategoryResponseDTO(
        UUID id,
        String name,
        String description
) {
}
