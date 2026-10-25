package com.INFINITY_TECH.INFINITY_TECH.controller;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.LoginRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.RefreshTokenDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.SignupRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.service.AuthService;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor

public class AuthController {
    private final AuthService userAccountService;

    @PostMapping("/signup")
    public GlobalResponse<String> signUp(@RequestBody @Valid SignupRequestDTO signupReq ){
        userAccountService.signUp(signupReq);
        return new GlobalResponse<>("SignUp Successfully");
    }
    @PostMapping("/login")
    public GlobalResponse<?> login(@RequestBody @Valid LoginRequestDTO loginRequestDTO){
        return userAccountService.login(loginRequestDTO);
    }
    @PostMapping("/refresh")
    public GlobalResponse<?> refresh(@RequestBody @Valid RefreshTokenDTO refreshTokenDTO){
        return userAccountService.renewRefreshToken(refreshTokenDTO);
    }
    @PostMapping("/logout")
    public GlobalResponse<?> logout(@RequestBody @Valid RefreshTokenDTO refreshTokenDTO) {
        userAccountService.logout(refreshTokenDTO);
        return new GlobalResponse<>("Logged out successfully");
    }
    @GetMapping("/all")
    public String all(){
        return "Done";
    }
}
