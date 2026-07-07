package com.example.reviewaffiliate.product.service;

import com.example.reviewaffiliate.category.domain.Category;
import com.example.reviewaffiliate.category.service.CategoryService;
import com.example.reviewaffiliate.global.exception.NotFoundException;
import com.example.reviewaffiliate.product.domain.Product;
import com.example.reviewaffiliate.product.dto.ProductRequest;
import com.example.reviewaffiliate.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public Product create(ProductRequest request) {
        Category category = categoryService.getById(request.categoryId());
        return productRepository.save(new Product(
                category,
                request.name(),
                request.brand(),
                request.imageUrl(),
                request.price(),
                request.coupangProductId()));
    }

    @Transactional
    public Product update(Long id, ProductRequest request) {
        Product product = getById(id);
        Category category = categoryService.getById(request.categoryId());
        product.update(category, request.name(), request.brand(), request.imageUrl(), request.price(), request.coupangProductId());
        return product;
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found. id=" + id));
    }

    public Product getWithCategoryById(Long id) {
        return productRepository.findWithCategoryById(id)
                .orElseThrow(() -> new NotFoundException("Product not found. id=" + id));
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }
}
