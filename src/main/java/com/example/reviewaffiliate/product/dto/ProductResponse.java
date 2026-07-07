package com.example.reviewaffiliate.product.dto;

import com.example.reviewaffiliate.product.domain.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        Long categoryId,
        String name,
        String brand,
        String imageUrl,
        BigDecimal price,
        String coupangProductId
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getCategory().getId(),
                product.getName(),
                product.getBrand(),
                product.getImageUrl(),
                product.getPrice(),
                product.getCoupangProductId());
    }
}
