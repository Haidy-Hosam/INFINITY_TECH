package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.LoginRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.RefreshTokenDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.SignupRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.LoginResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.RefreshResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.Role;
import com.INFINITY_TECH.INFINITY_TECH.entity.RefreshToken;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.repository.RefreshTokenRepo;
import com.INFINITY_TECH.INFINITY_TECH.repository.UserRepo;
import com.INFINITY_TECH.INFINITY_TECH.security.JwtHelper;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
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
    private final AuthenticationManager authenticationManager;

    @Transactional
    public GlobalResponse<?> signUp(SignupRequestDTO signupReq) {
        String email = signupReq.email();
        String username = signupReq.username().trim();

        if (userRepo.existsByEmail(email)) {
            throw CustomResponseException.duplicateResourceException(
                    "Email is already registered"
            );
        }
        if (userRepo.existsByDisplayUsername(username)) {
            throw CustomResponseException.duplicateResourceException(
                    "This Username is already registered"
            );
        }
        if ("admin".equalsIgnoreCase(username)) {
            throw CustomResponseException.badRequest("This username is reserved");
        }

        User newUser = new User();
        newUser.setEmail(email);
        newUser.setDisplayUsername(username);
        newUser.setPasswordHash(passwordEncoder.encode(signupReq.password()));
        newUser.setRole(Role.USER);
        newUser.setActive(true);

        userRepo.save(newUser);

        return new GlobalResponse<>("");
    }

    @Transactional
    public GlobalResponse<?> login(LoginRequestDTO loginRequestDTO) {
        String email = loginRequestDTO.email();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequestDTO.email(),
                            loginRequestDTO.password()
                    )
            );
        } catch (AuthenticationException e) {
            throw CustomResponseException.unauthorized(
                    "Invalid email or password"
            );
        }
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> CustomResponseException.unauthorized(
                        "Invalid email or password"
                ));

        if (!user.isActive()) {
            throw CustomResponseException.unauthorized(
                    "User account is inactive"
            );
        }

        String accessToken = jwtHelper.generateToken(user);
        String refreshToken = refreshTokenService.generateRefreshToken(user);
        LoginResponse loginResponse = new LoginResponse(
                user.getId(),
                user.getDisplayUsername(),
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

    @Transactional
    public void logout(RefreshTokenDTO request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
    }
}
