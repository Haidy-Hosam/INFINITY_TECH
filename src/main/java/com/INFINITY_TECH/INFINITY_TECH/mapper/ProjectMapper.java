package com.INFINITY_TECH.INFINITY_TECH.mapper;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CreateProjectRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.CategoryResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectDetailResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.shared.FileUrlBuilder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = {
                ProjectFileMapper.class,
                FileUrlBuilder.class
        }
)

public interface ProjectMapper {
    // DTO             <-           Entity
    @Mapping(
            target = "thumbnailUrl",
            source = "thumbnailFile.id",
            qualifiedByName = "buildFileUrl"
    )
    ProjectResponse toResponse(Project project);

    CategoryResponseDTO toCategoryInfo(Category category);
    @Mapping(
            target = "thumbnailUrl",
            source = "thumbnailFile.id",
            qualifiedByName = "buildFileUrl"
    )
    ProjectDetailResponse toDetailResponse(Project project);

    ProjectResponse.UserInfo toUserInfo(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "thumbnailFile", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "viewsCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "likes", ignore = true)
    @Mapping(target = "likesCount", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "files", ignore = true)
    @Mapping(target = "projectTags", ignore = true)
    Project toEntity(CreateProjectRequest request);
}
