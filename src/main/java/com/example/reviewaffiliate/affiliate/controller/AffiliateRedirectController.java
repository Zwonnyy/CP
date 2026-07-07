package com.example.reviewaffiliate.affiliate.controller;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.affiliate.service.AffiliateLinkService;
import com.example.reviewaffiliate.review.service.ReviewArticleService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class AffiliateRedirectController {

    private final AffiliateLinkService affiliateLinkService;
    private final ReviewArticleService reviewArticleService;

    public AffiliateRedirectController(AffiliateLinkService affiliateLinkService, ReviewArticleService reviewArticleService) {
        this.affiliateLinkService = affiliateLinkService;
        this.reviewArticleService = reviewArticleService;
    }

    @GetMapping("/out/{affiliateLinkId}")
    ResponseEntity<Void> redirect(@PathVariable Long affiliateLinkId, @RequestParam(required = false) Long articleId) {
        AffiliateLink affiliateLink = affiliateLinkService.getById(affiliateLinkId);
        if (articleId != null) {
            reviewArticleService.increaseClickCount(articleId);
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, URI.create(affiliateLink.getTrackingUrl()).toString())
                .build();
    }
}
