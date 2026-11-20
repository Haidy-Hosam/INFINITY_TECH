package com.INFINITY_TECH.INFINITY_TECH.controller;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProfileResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.service.ProfileService;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping("/me")
    public GlobalResponse<ProfileResponseDTO> getProfile(@AuthenticationPrincipal User currentUser) {
        return profileService.getProfile(currentUser);
    }

    @PatchMapping("/me")
    public void editProfile(
            @AuthenticationPrincipal User currentUser) {
    }

    @PatchMapping("/me/change_password")
    public void changePassword(@AuthenticationPrincipal User currentUser) {

    }
}
