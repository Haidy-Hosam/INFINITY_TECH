package com.INFINITY_TECH.INFINITY_TECH.mapper;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)

public interface ProjectMapper {
    // DTO             <-           Entity
    ProjectResponse toResponse(Project project);

    ProjectResponse.CategoryInfo toCategoryInfo(Category category);
}
