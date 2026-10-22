package com.INFINITY_TECH.INFINITY_TECH.mapper;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CategoryRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.CategoryResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface CategoryMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projects", ignore = true)
    Category toEntity(CategoryRequestDTO categoryDTO);

    CategoryResponseDTO toResponse(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "projects", ignore = true)
    void updateCategory(
            CategoryRequestDTO categoryDTO,
            @MappingTarget Category category
    );
}
