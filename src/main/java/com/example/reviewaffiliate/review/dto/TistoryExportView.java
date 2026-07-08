package com.example.reviewaffiliate.review.dto;

import java.util.List;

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
        boolean hasHeroImage,
        boolean titleLengthOk,
        boolean metaDescriptionLengthOk,
        boolean noindex,
        boolean readyToPublish,
        List<String> warnings
) {
}
