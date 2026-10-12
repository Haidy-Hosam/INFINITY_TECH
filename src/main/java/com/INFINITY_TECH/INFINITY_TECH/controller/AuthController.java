package com.INFINITY_TECH.INFINITY_TECH.controller;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.LoginRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.RefreshTokenDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.SignupRequest;
import com.INFINITY_TECH.INFINITY_TECH.service.AuthService;
import com.INFINITY_TECH.INFINITY_TECH.shared.GlobalResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor

public class AuthController {
    private final AuthService userAccountService;

    @PostMapping("/signup")
    public GlobalResponse<String> signUp(@RequestBody @Valid SignupRequest signupReq ){
        userAccountService.signUp(signupReq);
        return new GlobalResponse<>("SignUp Successfully");
    }
    @PostMapping("/login")
    public GlobalResponse<?> login(@RequestBody @Valid LoginRequest loginRequest){
        return userAccountService.login(loginRequest);
    }
    @PostMapping("/refresh")
    public GlobalResponse<?> refresh(@RequestBody @Valid RefreshTokenDTO refreshTokenDTO){
        return userAccountService.renewRefreshToken(refreshTokenDTO);
    }
}
