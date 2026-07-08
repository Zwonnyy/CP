package com.example.reviewaffiliate.review.dto;

import com.example.reviewaffiliate.review.domain.ReviewStatus;
import com.example.reviewaffiliate.review.domain.ReviewContentType;
import com.example.reviewaffiliate.review.domain.ReviewOperationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewArticleRequest(
        @NotNull Long productId,
        @NotNull Long categoryId,
        @NotBlank @Size(max = 250) String title,
        @NotBlank @Size(max = 200) String slug,
        @NotBlank @Size(max = 500) String summary,
        @NotBlank String content,
        @NotBlank @Size(max = 250) String metaTitle,
        @NotBlank @Size(max = 300) String metaDescription,
        @NotBlank @Size(max = 150) String targetKeyword,
        @Size(max = 1000) String tistoryUrl,
        @Size(max = 500) String tistoryTags,
        @Size(max = 1000) String heroImageUrl,
        ReviewContentType contentType,
        ReviewOperationStatus operationStatus,
        Boolean noindex,
        ReviewStatus status
) {
    public boolean noindexOrDefault() {
        return noindex != null && noindex;
    }

    public ReviewContentType contentTypeOrDefault() {
        return contentType == null ? ReviewContentType.RECOMMENDATION : contentType;
    }

    public ReviewOperationStatus operationStatusOrDefault() {
        return operationStatus == null ? ReviewOperationStatus.DRAFTING : operationStatus;
    }
}
