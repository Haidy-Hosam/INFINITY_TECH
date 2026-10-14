package com.INFINITY_TECH.INFINITY_TECH.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
public class CategoriesController {
    @GetMapping
    public void allCategories(){
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public void addCategory(){
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public void editCategory(){
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping
    public void deleteCategory(){
    }
}
