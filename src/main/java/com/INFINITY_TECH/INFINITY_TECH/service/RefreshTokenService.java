package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;
import com.INFINITY_TECH.INFINITY_TECH.entity.RefreshToken;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.repository.RefreshTokenRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Getter
@Setter
public class RefreshTokenService {
    private final RefreshTokenRepo refreshTokenRepo;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private final SecureRandom secureRandom = new SecureRandom();

    private String generateRawToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 is not available", e
            );
        }
    }

    @Transactional
    public String generateRefreshToken(User user) {
        String rawToken = generateRawToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setExpiryDate(
                Instant.now().plusMillis(refreshTokenExpiration)
        );
        refreshToken.setRevoked(false);

        refreshTokenRepo.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public String renewRefreshToken(String rawToken) {
        String tokenHash = hashToken(rawToken);
        RefreshToken oldToken = refreshTokenRepo
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        CustomResponseException.unauthorized(
                                "Invalid refresh token"
                        )
                );

        if (oldToken.isRevoked()) {
            throw CustomResponseException.unauthorized(
                    "Refresh token has been revoked"
            );
        }

        if (!oldToken.getExpiryDate().isAfter(Instant.now())) {
            throw CustomResponseException.unauthorized(
                    "Refresh token has expired"
            );
        }

        oldToken.setRevoked(true);
        refreshTokenRepo.save(oldToken);

        return generateRefreshToken(oldToken.getUser());
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw CustomResponseException.unauthorized(
                    "Refresh token is required"
            );
        }

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepo
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        CustomResponseException.unauthorized(
                                "Invalid refresh token"
                        )
                );

        if (refreshToken.isRevoked()) {
            throw CustomResponseException.unauthorized(
                    "Refresh token has already been revoked"
            );
        }

        if (!refreshToken.getExpiryDate().isAfter(Instant.now())) {
            throw CustomResponseException.unauthorized(
                    "Refresh token has expired"
            );
        }

        refreshToken.setRevoked(true);
        refreshTokenRepo.save(refreshToken);
    }
}
