package com.example.reviewaffiliate.affiliate.service;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkRequest;
import com.example.reviewaffiliate.affiliate.repository.AffiliateLinkRepository;
import com.example.reviewaffiliate.global.exception.NotFoundException;
import com.example.reviewaffiliate.product.domain.Product;
import com.example.reviewaffiliate.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AffiliateLinkService {

    private final AffiliateLinkRepository affiliateLinkRepository;
    private final ProductService productService;

    public AffiliateLinkService(AffiliateLinkRepository affiliateLinkRepository, ProductService productService) {
        this.affiliateLinkRepository = affiliateLinkRepository;
        this.productService = productService;
    }

    @Transactional
    public AffiliateLink create(Long productId, AffiliateLinkRequest request) {
        Product product = productService.getById(productId);
        return affiliateLinkRepository.save(new AffiliateLink(
                product,
                request.provider(),
                request.originalUrl(),
                request.trackingUrl(),
                request.active() == null || request.active()));
    }

    @Transactional
    public AffiliateLink update(Long id, AffiliateLinkRequest request) {
        AffiliateLink affiliateLink = getById(id);
        affiliateLink.update(request.provider(), request.originalUrl(), request.trackingUrl(), request.active() == null || request.active());
        return affiliateLink;
    }

    public AffiliateLink getById(Long id) {
        return affiliateLinkRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Affiliate link not found. id=" + id));
    }

    public AffiliateLink getActiveByProduct(Product product) {
        return affiliateLinkRepository.findFirstByProductAndActiveTrueOrderByIdDesc(product)
                .orElseThrow(() -> new NotFoundException("Active affiliate link not found. productId=" + product.getId()));
    }

    public List<AffiliateLink> findByProductId(Long productId) {
        return affiliateLinkRepository.findByProductIdOrderByIdDesc(productId);
    }
}
