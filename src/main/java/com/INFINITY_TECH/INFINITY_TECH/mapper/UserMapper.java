package com.INFINITY_TECH.INFINITY_TECH.mapper;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.UserLinkRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProfileResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.UserLinkResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.entity.UserLink;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {

    ProfileResponseDTO toProfileResponse(User user);

    UserLinkResponseDTO toLinkResponse(UserLink link);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    UserLink toLinkEntity(UserLinkRequestDTO dto);
}