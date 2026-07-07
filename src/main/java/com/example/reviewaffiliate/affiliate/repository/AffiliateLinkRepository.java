package com.example.reviewaffiliate.affiliate.repository;

import com.example.reviewaffiliate.affiliate.domain.AffiliateLink;
import com.example.reviewaffiliate.product.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AffiliateLinkRepository extends JpaRepository<AffiliateLink, Long> {

    List<AffiliateLink> findByProductIdOrderByIdDesc(Long productId);

    Optional<AffiliateLink> findFirstByProductAndActiveTrueOrderByIdDesc(Product product);
}
