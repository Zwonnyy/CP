package com.example.reviewaffiliate.affiliate.service;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.affiliate.domain.AffiliateProvider;
import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkHealth;
import com.example.reviewaffiliate.affiliate.dto.AffiliateLinkRequest;
import com.example.reviewaffiliate.affiliate.repository.AffiliateLinkRepository;
import com.example.reviewaffiliate.category.domain.Category;
import com.example.reviewaffiliate.product.domain.Product;
import com.example.reviewaffiliate.product.repository.ProductRepository;
import com.example.reviewaffiliate.product.service.ProductService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AffiliateLinkServiceTest {

    private final AffiliateLinkRepository repository = mock(AffiliateLinkRepository.class);
    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final ProductService productService = new ProductService(productRepository, null);
    private final AffiliateLinkService service = new AffiliateLinkService(repository, productService);

    @Test
    void acceptsHttpsCoupangLinks() {
        Product product = product();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(repository.save(any(AffiliateLink.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.create(1L, new AffiliateLinkRequest(
                AffiliateProvider.COUPANG,
                "https://www.coupang.com/vp/products/1",
                "https://link.coupang.com/a/example",
                true));

        verify(repository).save(any(AffiliateLink.class));
    }

    @Test
    void rejectsNonHttpsTrackingUrl() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product()));

        assertThatThrownBy(() -> service.create(1L, new AffiliateLinkRequest(
                AffiliateProvider.COUPANG,
                "https://www.coupang.com/vp/products/1",
                "http://link.coupang.com/a/example",
                true)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("HTTPS");
    }

    @Test
    void rejectsLookalikeCoupangHost() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product()));

        assertThatThrownBy(() -> service.create(1L, new AffiliateLinkRequest(
                AffiliateProvider.COUPANG,
                "https://www.coupang.com.evil.example/products/1",
                "https://link.coupang.com/a/example",
                true)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("쿠팡 도메인");
    }

    @Test
    void healthWarnsForNonAllowlistedHost() {
        Product product = product();
        AffiliateLink link = new AffiliateLink(
                product,
                AffiliateProvider.COUPANG,
                "https://www.coupang.com/vp/products/1",
                "https://foo.coupang.com/a/example",
                true);
        when(repository.findFirstByProductAndActiveTrueOrderByIdDesc(product)).thenReturn(Optional.of(link));

        AffiliateLinkHealth health = service.healthByProduct(product);

        assertThat(health.ready()).isFalse();
        assertThat(health.label()).contains("도메인");
    }

    private Product product() {
        return new Product(new Category("생활", "living", "생활용품"), "테스트 상품", "브랜드", "", null, "1");
    }
}
