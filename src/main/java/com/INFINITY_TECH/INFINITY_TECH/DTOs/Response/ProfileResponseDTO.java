package com.INFINITY_TECH.INFINITY_TECH.DTOs.Response;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.UserLinkRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.Role;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProfileResponseDTO(
        UUID id,
        String displayUsername,
        String email,
        Role role,
        String bio,
        Instant createdAt,
        boolean active,
        List<UserLinkRequestDTO> links
) {
}
