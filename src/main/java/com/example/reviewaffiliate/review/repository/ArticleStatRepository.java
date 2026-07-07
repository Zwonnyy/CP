package com.example.reviewaffiliate.review.repository;

import com.example.reviewaffiliate.review.domain.ArticleStat;
import com.example.reviewaffiliate.review.domain.ReviewArticle;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArticleStatRepository extends JpaRepository<ArticleStat, Long> {

    Optional<ArticleStat> findByReviewArticle(ReviewArticle reviewArticle);

    @Override
    @EntityGraph(attributePaths = {"reviewArticle", "reviewArticle.product"})
    List<ArticleStat> findAll();
}
