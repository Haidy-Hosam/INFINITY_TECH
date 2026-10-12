package com.INFINITY_TECH.INFINITY_TECH.DTOs.Response;

import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.Role;

import java.util.UUID;

public record LoginResponse(
        UUID id,
        String username,
        String email,
        Role role,
        String accessToken,
        String refreshToken
) {
}
