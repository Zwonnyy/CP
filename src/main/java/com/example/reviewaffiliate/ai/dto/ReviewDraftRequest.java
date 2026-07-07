package com.example.reviewaffiliate.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewDraftRequest(
        @NotNull Long productId,
        @NotNull Long categoryId,
        @NotBlank @Size(max = 150) String targetKeyword,
        @Size(max = 300) String searchIntent,
        @Size(max = 300) String audience,
        @Size(max = 100) String tone
) {
}
