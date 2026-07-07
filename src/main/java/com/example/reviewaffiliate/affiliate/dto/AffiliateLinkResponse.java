package com.example.reviewaffiliate.affiliate.dto;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.affiliate.domain.AffiliateProvider;

public record AffiliateLinkResponse(
        Long id,
        Long productId,
        AffiliateProvider provider,
        String originalUrl,
        String trackingUrl,
        boolean active
) {
    public static AffiliateLinkResponse from(AffiliateLink affiliateLink) {
        return new AffiliateLinkResponse(
                affiliateLink.getId(),
                affiliateLink.getProduct().getId(),
                affiliateLink.getProvider(),
                affiliateLink.getOriginalUrl(),
                affiliateLink.getTrackingUrl(),
                affiliateLink.isActive());
    }
}
