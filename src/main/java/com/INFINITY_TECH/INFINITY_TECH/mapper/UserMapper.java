package com.INFINITY_TECH.INFINITY_TECH.mapper;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProfileResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {

    @Mapping(target = "projectsCount", source = "projectsCount")
    @Mapping(target = "totalViews", source = "totalViews")
    ProfileResponseDTO toProfileResponse(User user , long projectsCount , long totalViews);
}