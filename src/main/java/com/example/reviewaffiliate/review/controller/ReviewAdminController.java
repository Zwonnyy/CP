package com.example.reviewaffiliate.review.controller;

import com.example.reviewaffiliate.review.dto.ReviewArticleRequest;
import com.example.reviewaffiliate.review.dto.ReviewArticleResponse;
import com.example.reviewaffiliate.review.service.ReviewArticleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/reviews")
public class ReviewAdminController {

    private final ReviewArticleService reviewArticleService;

    public ReviewAdminController(ReviewArticleService reviewArticleService) {
        this.reviewArticleService = reviewArticleService;
    }

    @PostMapping
    ReviewArticleResponse create(@RequestBody @Valid ReviewArticleRequest request) {
        return ReviewArticleResponse.from(reviewArticleService.create(request));
    }

    @PutMapping("/{id}")
    ReviewArticleResponse update(@PathVariable Long id, @RequestBody @Valid ReviewArticleRequest request) {
        return ReviewArticleResponse.from(reviewArticleService.update(id, request));
    }

    @PatchMapping("/{id}/publish")
    ReviewArticleResponse publish(@PathVariable Long id) {
        return ReviewArticleResponse.from(reviewArticleService.publish(id));
    }

    @PatchMapping("/{id}/hide")
    ReviewArticleResponse hide(@PathVariable Long id) {
        return ReviewArticleResponse.from(reviewArticleService.hide(id));
    }

    @GetMapping
    List<ReviewArticleResponse> findAll() {
        return reviewArticleService.findAll().stream()
                .map(ReviewArticleResponse::from)
                .toList();
    }
}
