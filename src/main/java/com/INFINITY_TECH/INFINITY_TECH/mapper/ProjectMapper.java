package com.INFINITY_TECH.INFINITY_TECH.mapper;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CreateProjectRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)

public interface ProjectMapper {
    // DTO             <-           Entity
    ProjectResponse toResponse(Project project);

    ProjectResponse.CategoryInfo toCategoryInfo(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "thumbnailUrl", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "viewsCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "likes", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "files", ignore = true)
    @Mapping(target = "projectTags", ignore = true)
    Project toEntity(CreateProjectRequest request);
}
