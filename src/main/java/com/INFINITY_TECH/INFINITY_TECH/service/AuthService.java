package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.LoginRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.RefreshTokenDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.SignupRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.LoginResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.RefreshResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.Role;
import com.INFINITY_TECH.INFINITY_TECH.entity.RefreshToken;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.repository.RefreshTokenRepo;
import com.INFINITY_TECH.INFINITY_TECH.repository.UserRepo;
import com.INFINITY_TECH.INFINITY_TECH.security.JwtHelper;
import com.INFINITY_TECH.INFINITY_TECH.shared.CustomResponseException;
import com.INFINITY_TECH.INFINITY_TECH.shared.GlobalResponse;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepo userRepo;
    private final JwtHelper jwtHelper;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepo refreshTokenRepo;

    @Transactional
    public GlobalResponse<?> signUp(SignupRequest signupReq) {
        String email = signupReq.email();
        String username = signupReq.username().trim();

        if (userRepo.existsByEmail(email)) {
            throw CustomResponseException.conflict(
                    "Email is already registered"
            );
        }
        if (userRepo.existsByUsername(username)) {
            throw CustomResponseException.conflict(
                    "This Username is already registered"
            );
        }

        User newUser = new User();
        newUser.setEmail(email);
        newUser.setUsername(username);
        newUser.setPasswordHash(passwordEncoder.encode(signupReq.password()));
        newUser.setRole(Role.USER);
        newUser.setActive(true);

        userRepo.save(newUser);

        return new GlobalResponse<>(newUser);
    }

    @Transactional
    public GlobalResponse<?> login(LoginRequest loginRequest) {
        String email = loginRequest.email();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> CustomResponseException.unauthorized(
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                loginRequest.password(),
                user.getPasswordHash()) || !user.isActive()) {

            throw CustomResponseException.unauthorized(
                    "Invalid email or password"
            );
        }

        String accessToken = jwtHelper.generateToken(user);
        String refreshToken = refreshTokenService.generateRefreshToken(user);
        LoginResponse loginResponse = new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                accessToken,
                refreshToken
        );
        return new GlobalResponse<>(loginResponse);
    }

    @Transactional
    public GlobalResponse<?> renewRefreshToken(RefreshTokenDTO refreshTokenDTO) {
        String newRefreshToken = refreshTokenService.renewRefreshToken(refreshTokenDTO.refreshToken());

        RefreshToken token = refreshTokenRepo.findByTokenHash(refreshTokenService.hashToken(newRefreshToken)).orElseThrow(() ->
                new IllegalStateException(
                        "New refresh token was not saved"
                )
        );
        User user = token.getUser();
        if (!user.isActive()) {
            throw CustomResponseException.unauthorized(
                    "User account is inactive"
            );
        }
        String newAccessToken = jwtHelper.generateToken(user);
        RefreshResponseDTO response = new RefreshResponseDTO(
                newAccessToken,
                newRefreshToken);

        return new GlobalResponse<>(response);
    }
}
