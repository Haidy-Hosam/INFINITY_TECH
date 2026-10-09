package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.LoginRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.SignupRequest;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.Role;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.repository.UserRepo;
import com.INFINITY_TECH.INFINITY_TECH.shared.CustomResponseException;
import com.INFINITY_TECH.INFINITY_TECH.shared.GlobalResponse;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@RequiredArgsConstructor
@Service
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepo userRepo;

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

    @Transactional(readOnly = true)
    public GlobalResponse<?> login(LoginRequest loginRequest) {
        String email = loginRequest.email();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> CustomResponseException.unauthorized(
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                loginRequest.password(),
                user.getPasswordHash())) {

            throw CustomResponseException.unauthorized(
                    "Invalid email or password"
            );
        }

        return new GlobalResponse<>("Login credentials are valid");
    }
}
