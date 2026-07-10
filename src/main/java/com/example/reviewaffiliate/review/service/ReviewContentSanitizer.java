package com.example.reviewaffiliate.review.service;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

@Component
public class ReviewContentSanitizer {

    private static final Safelist REVIEW_CONTENT_SAFELIST = Safelist.none()
            .addTags("h2", "h3", "p", "ul", "ol", "li", "strong", "em", "br", "blockquote", "a", "img")
            .addAttributes("a", "href", "title", "target", "rel")
            .addAttributes("img", "src", "alt")
            .addProtocols("a", "href", "http", "https")
            .addProtocols("img", "src", "http", "https");

    public String sanitize(String content) {
        if (content == null) {
            return "";
        }
        return Jsoup.clean(content, REVIEW_CONTENT_SAFELIST);
    }
}
