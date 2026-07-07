package com.example.reviewaffiliate.affiliate.dto;

import com.example.reviewaffiliate.affiliate.domain.AffiliateProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AffiliateLinkRequest(
        @NotNull AffiliateProvider provider,
        @NotBlank @Size(max = 1500) String originalUrl,
        @NotBlank @Size(max = 1500) String trackingUrl,
        Boolean active
) {
}
