package com.example.reviewaffiliate.review.dto;

public record TistoryExportView(
        Long articleId,
        String title,
        String html,
        String tags,
        String tistoryUrl,
        String tistoryWriteUrl,
        String buyLink,
        boolean hasAffiliateLink,
        boolean hasDisclosure,
        boolean hasTags,
        boolean noindex
) {
}
