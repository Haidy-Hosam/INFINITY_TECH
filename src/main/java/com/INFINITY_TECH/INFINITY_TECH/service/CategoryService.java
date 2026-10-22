package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CategoryRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.CategoryResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import com.INFINITY_TECH.INFINITY_TECH.mapper.CategoryMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.CategoryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryMapper categoryMapper;
    private final CategoryRepo categoryRepo;


    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepo.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public Category addCategory(CategoryRequestDTO categoryDTO) {
        Category category = categoryMapper.toEntity(categoryDTO);
        return categoryRepo.save(category);
    }
}
