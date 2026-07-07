package com.example.reviewaffiliate.category.service;

import com.example.reviewaffiliate.category.domain.Category;
import com.example.reviewaffiliate.category.dto.CategoryRequest;
import com.example.reviewaffiliate.category.repository.CategoryRepository;
import com.example.reviewaffiliate.global.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public Category create(CategoryRequest request) {
        return categoryRepository.save(new Category(request.name(), request.slug(), request.description()));
    }

    @Transactional
    public Category update(Long id, CategoryRequest request) {
        Category category = getById(id);
        category.update(request.name(), request.slug(), request.description());
        return category;
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found. id=" + id));
    }

    public Category getBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Category not found. slug=" + slug));
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }
}
