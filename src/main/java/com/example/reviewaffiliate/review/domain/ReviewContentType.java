package com.example.reviewaffiliate.review.domain;

public enum ReviewContentType {
    RECOMMENDATION("추천형"),
    COMPARISON("비교형"),
    HANDS_ON("후기형"),
    CHECKLIST("체크리스트형"),
    PROMOTION("기획전형");

    private final String label;

    ReviewContentType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
