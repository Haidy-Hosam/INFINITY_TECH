package com.INFINITY_TECH.INFINITY_TECH.controller;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CategoryRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.CategoryResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.Category;
import com.INFINITY_TECH.INFINITY_TECH.repository.CategoryRepo;
import com.INFINITY_TECH.INFINITY_TECH.service.CategoryService;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoriesController {
    private final CategoryService categoryService;

    @GetMapping
    public GlobalResponse<List<CategoryResponseDTO>> allCategories() {
        List<CategoryResponseDTO> categories = categoryService.getAllCategories();
        return new GlobalResponse<>(categories);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/addcategory")
    public GlobalResponse<CategoryResponseDTO> addCategory(@Valid @RequestBody CategoryRequestDTO categoryDTO) {
        CategoryResponseDTO category = categoryService.addCategory(categoryDTO);
        return new GlobalResponse<>(category);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/editcategory/{categoryId}")
    public GlobalResponse<CategoryResponseDTO> editCategory(
            @PathVariable UUID categoryId,
            @Valid @RequestBody CategoryRequestDTO categoryDTO) {

        CategoryResponseDTO categoryResponse = categoryService.editCategory(categoryId , categoryDTO);
        return new GlobalResponse<>(categoryResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{categoryId}")
    public GlobalResponse<String> deleteCategory(@PathVariable UUID categoryId) {
        categoryService.deleteCategory(categoryId);
        return new GlobalResponse<>("Category deleted successfully");
    }
}
