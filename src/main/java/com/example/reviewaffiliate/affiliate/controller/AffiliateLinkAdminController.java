package com.example.reviewaffiliate.affiliate.controller;

import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkRequest;
import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkResponse;
import com.example.reviewaffiliate.affiliate.service.AffiliateLinkService;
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
@RequestMapping("/admin")
public class AffiliateLinkAdminController {

    private final AffiliateLinkService affiliateLinkService;

    public AffiliateLinkAdminController(AffiliateLinkService affiliateLinkService) {
        this.affiliateLinkService = affiliateLinkService;
    }

    @PostMapping("/products/{productId}/affiliate-links")
    AffiliateLinkResponse create(@PathVariable Long productId, @RequestBody @Valid AffiliateLinkRequest request) {
        return AffiliateLinkResponse.from(affiliateLinkService.create(productId, request));
    }

    @PutMapping("/affiliate-links/{id}")
    AffiliateLinkResponse update(@PathVariable Long id, @RequestBody @Valid AffiliateLinkRequest request) {
        return AffiliateLinkResponse.from(affiliateLinkService.update(id, request));
    }

    @GetMapping("/products/{productId}/affiliate-links")
    List<AffiliateLinkResponse> findByProduct(@PathVariable Long productId) {
        return affiliateLinkService.findByProductId(productId).stream()
                .map(AffiliateLinkResponse::from)
                .toList();
    }
}
