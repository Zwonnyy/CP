package com.example.reviewaffiliate.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotNull Long categoryId,
        @NotBlank @Size(max = 200) String name,
        @Size(max = 100) String brand,
        @Size(max = 1000) String imageUrl,
        BigDecimal price,
        @Size(max = 100) String coupangProductId
) {
}
