package com.example.reviewaffiliate.review.repository;

import com.example.reviewaffiliate.review.domain.ReviewArticle;
import com.example.reviewaffiliate.review.domain.ReviewStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewArticleRepository extends JpaRepository<ReviewArticle, Long> {

    @EntityGraph(attributePaths = {"product", "category"})
    Optional<ReviewArticle> findBySlugAndStatus(String slug, ReviewStatus status);

    @EntityGraph(attributePaths = {"product", "category"})
    Optional<ReviewArticle> findWithProductAndCategoryById(Long id);

    @EntityGraph(attributePaths = {"product", "category"})
    List<ReviewArticle> findTop20ByStatusOrderByPublishedAtDesc(ReviewStatus status);

    @EntityGraph(attributePaths = {"product", "category"})
    List<ReviewArticle> findByCategorySlugAndStatusOrderByPublishedAtDesc(String categorySlug, ReviewStatus status);

    @EntityGraph(attributePaths = {"product", "category"})
    List<ReviewArticle> findByStatusOrderByPublishedAtDesc(ReviewStatus status);

    @Override
    @EntityGraph(attributePaths = {"product", "category"})
    List<ReviewArticle> findAll();
}
