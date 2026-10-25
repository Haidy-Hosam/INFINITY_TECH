package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CategoryRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.CategoryResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import com.INFINITY_TECH.INFINITY_TECH.mapper.CategoryMapper;
import com.INFINITY_TECH.INFINITY_TECH.repository.CategoryRepo;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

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

    @Transactional
    public CategoryResponseDTO addCategory(CategoryRequestDTO categoryDTO) {
        Category category = categoryMapper.toEntity(categoryDTO);

        Category savedCategory = categoryRepo.save(category);

        return categoryMapper.toResponse(savedCategory);
    }

    @Transactional
    public CategoryResponseDTO editCategory(UUID categoryId, CategoryRequestDTO categoryDTO) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("Category not found"));

        categoryMapper.updateCategory(categoryDTO, category);
        Category updatedCategory = categoryRepo.save(category);
        return categoryMapper.toResponse(updatedCategory);
    }

    @Transactional
    public void deleteCategory(UUID categoryId) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("Category not found"));

        categoryRepo.delete(category);
    }
}