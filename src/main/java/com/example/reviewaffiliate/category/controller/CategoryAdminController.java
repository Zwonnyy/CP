package com.example.reviewaffiliate.category.controller;

import com.example.reviewaffiliate.category.dto.CategoryRequest;
import com.example.reviewaffiliate.category.dto.CategoryResponse;
import com.example.reviewaffiliate.category.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/categories")
public class CategoryAdminController {

    private final CategoryService categoryService;

    public CategoryAdminController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    CategoryResponse create(@RequestBody @Valid CategoryRequest request) {
        return CategoryResponse.from(categoryService.create(request));
    }

    @PutMapping("/{id}")
    CategoryResponse update(@PathVariable Long id, @RequestBody @Valid CategoryRequest request) {
        return CategoryResponse.from(categoryService.update(id, request));
    }

    @GetMapping
    List<CategoryResponse> findAll() {
        return categoryService.findAll().stream()
                .map(CategoryResponse::from)
                .toList();
    }
}
