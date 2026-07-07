package com.example.reviewaffiliate.product.controller;

import com.example.reviewaffiliate.product.dto.ProductRequest;
import com.example.reviewaffiliate.product.dto.ProductResponse;
import com.example.reviewaffiliate.product.service.ProductService;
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
@RequestMapping("/admin/products")
public class ProductAdminController {

    private final ProductService productService;

    public ProductAdminController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    ProductResponse create(@RequestBody @Valid ProductRequest request) {
        return ProductResponse.from(productService.create(request));
    }

    @PutMapping("/{id}")
    ProductResponse update(@PathVariable Long id, @RequestBody @Valid ProductRequest request) {
        return ProductResponse.from(productService.update(id, request));
    }

    @GetMapping
    List<ProductResponse> findAll() {
        return productService.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }
}
