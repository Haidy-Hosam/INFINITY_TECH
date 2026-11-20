package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.UpdateProfileRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProfileResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.entity.UserLink;
import com.INFINITY_TECH.INFINITY_TECH.mapper.UserMapper;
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

    @Transactional(readOnly = true)
    public GlobalResponse<ProfileResponseDTO> getProfile(User currentUser) {
        User user = userRepo.findById(currentUser.getId())
                .orElseThrow(() -> CustomResponseException.resourceNotFound("User not found"));
        ProfileResponseDTO profileResponseDTO = userMapper.toProfileResponse(user);
        return new GlobalResponse<>(profileResponseDTO);
    }

//    @Transactional
//    public ProfileResponseDTO editProfile(User currentUser, UpdateProfileRequestDTO updateProfileRequestDTO) {
//        User user = userRepo.findById(currentUser.getId())
//                .orElseThrow(() -> CustomResponseException.resourceNotFound("User not found"));
//
//        if (updateProfileRequestDTO.displayUsername() == null && updateProfileRequestDTO.bio() == null && updateProfileRequestDTO.links() == null) {
//            throw CustomResponseException.badRequest("No Update Data Provided");
//        }
//        if (updateProfileRequestDTO.displayUsername() != null) {
//            if ("admin".equalsIgnoreCase(updateProfileRequestDTO.displayUsername())) {
//                throw CustomResponseException.badRequest("This username is reserved");
//            }
//            if (userRepo.existsByDisplayUsername(updateProfileRequestDTO.displayUsername())) {
//                throw CustomResponseException.duplicateResourceException("This Username is already registered");
//            }
//            user.setDisplayUsername(updateProfileRequestDTO.displayUsername());
//        }
//        if (updateProfileRequestDTO.bio() != null) {
//            user.setBio(updateProfileRequestDTO.bio());
//        }
//        if (updateProfileRequestDTO.links() != null) {
//            user.getLinks().clear();
//            for (UserLinkRequestDTO dto : updateProfileRequestDTO.links()) {
//                UserLink link = userMapper.toLinkEntity(dto);
//                link.setUser(user);
//                user.getLinks().add(link);
//            }
//
//        }
//        userRepo.saveAndFlush(user);
//        return userMapper.toProfileResponse(user);
//    }
}