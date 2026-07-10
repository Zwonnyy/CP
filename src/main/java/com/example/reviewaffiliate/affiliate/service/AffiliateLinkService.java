package com.example.reviewaffiliate.affiliate.service;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.affiliate.domain.AffiliateProvider;
import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkHealth;
import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkRequest;
import com.example.reviewaffiliate.affiliate.repository.AffiliateLinkRepository;
import com.example.reviewaffiliate.global.exception.NotFoundException;
import com.example.reviewaffiliate.product.domain.Product;
import com.example.reviewaffiliate.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AffiliateLinkService {

    private static final Set<String> COUPANG_ALLOWED_HOSTS = Set.of(
            "coupang.com",
            "www.coupang.com",
            "link.coupang.com"
    );

    private final AffiliateLinkRepository affiliateLinkRepository;
    private final ProductService productService;

    public AffiliateLinkService(AffiliateLinkRepository affiliateLinkRepository, ProductService productService) {
        this.affiliateLinkRepository = affiliateLinkRepository;
        this.productService = productService;
    }

    @Transactional
    public AffiliateLink create(Long productId, AffiliateLinkRequest request) {
        Product product = productService.getById(productId);
        validate(request);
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
        validate(request);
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

    public AffiliateLinkHealth healthByProduct(Product product) {
        try {
            AffiliateLink link = getActiveByProduct(product);
            URI trackingUri = new URI(link.getTrackingUrl());
            if (!"https".equalsIgnoreCase(trackingUri.getScheme()) && !"http".equalsIgnoreCase(trackingUri.getScheme())) {
                return AffiliateLinkHealth.warning("링크 URL 형식 오류");
            }
            String host = trackingUri.getHost() == null ? "" : trackingUri.getHost().toLowerCase();
            if (link.getProvider() == AffiliateProvider.COUPANG && !isAllowedCoupangHost(host)) {
                return AffiliateLinkHealth.warning("쿠팡 도메인 확인 필요");
            }
            return AffiliateLinkHealth.ok("쿠팡 링크 정상");
        } catch (NotFoundException exception) {
            return AffiliateLinkHealth.warning("쿠팡 링크 없음");
        } catch (URISyntaxException | IllegalArgumentException exception) {
            return AffiliateLinkHealth.warning("링크 URL 형식 오류");
        }
    }

    private void validate(AffiliateLinkRequest request) {
        validateUrl("원본 URL", request.originalUrl(), request.provider());
        validateUrl("추적 URL", request.trackingUrl(), request.provider());
    }

    private void validateUrl(String label, String value, AffiliateProvider provider) {
        try {
            URI uri = new URI(value);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                throw new IllegalArgumentException(label + "은 HTTPS URL이어야 합니다.");
            }
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
            if (provider == AffiliateProvider.COUPANG && !isAllowedCoupangHost(host)) {
                throw new IllegalArgumentException(label + "은 허용된 쿠팡 도메인이어야 합니다.");
            }
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException(label + " 형식이 올바르지 않습니다.", exception);
        }
    }

    private boolean isAllowedCoupangHost(String host) {
        return COUPANG_ALLOWED_HOSTS.contains(host);
    }
}
