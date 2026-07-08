package com.example.reviewaffiliate.review.domain;

public enum ReviewOperationStatus {
    KEYWORD_PLANNED("키워드 후보"),
    DRAFTING("초안 작성"),
    REVIEWING("검수 중"),
    READY_TO_EXPORT("티스토리 발행 준비"),
    EXPORTED("티스토리 발행 완료"),
    NEEDS_LINK_CHECK("링크 점검 필요"),
    NEEDS_UPDATE("업데이트 필요"),
    LOW_PERFORMANCE("성과 낮음");

    private final String label;

    ReviewOperationStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
