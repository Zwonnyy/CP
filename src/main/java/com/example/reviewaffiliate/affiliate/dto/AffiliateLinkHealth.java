package com.example.reviewaffiliate.affiliate.dto;

public record AffiliateLinkHealth(
        boolean ready,
        String label,
        String level
) {
    public static AffiliateLinkHealth ok(String label) {
        return new AffiliateLinkHealth(true, label, "ok");
    }

    public static AffiliateLinkHealth warning(String label) {
        return new AffiliateLinkHealth(false, label, "warning");
    }
}
