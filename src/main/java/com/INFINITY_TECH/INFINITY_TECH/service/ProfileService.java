package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProfileResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.mapper.UserMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;
import com.INFINITY_TECH.INFINITY_TECH.repository.UserRepo;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserRepo userRepo;
    private final UserMapper userMapper;
    private final ProjectRepo projectRepo;

    @Transactional(readOnly = true)
    public GlobalResponse<ProfileResponseDTO> getProfile(User currentUser) {
        User user = userRepo.findById(currentUser.getId())
                .orElseThrow(() -> CustomResponseException.resourceNotFound("User not found"));
        long projectsCount = projectRepo.countByUserIdAndDeletedAtIsNull(currentUser.getId());
        long totalViews = projectRepo.sumViewsByUserId(currentUser.getId());
        ProfileResponseDTO profileResponseDTO = userMapper.toProfileResponse(user , projectsCount , totalViews);
        return new GlobalResponse<>(profileResponseDTO);
    }
}