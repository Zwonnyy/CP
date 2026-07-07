package com.example.reviewaffiliate.seo.controller;

import com.example.reviewaffiliate.global.config.AppProperties;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RobotsController {

    private final AppProperties appProperties;

    public RobotsController(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    String robots() {
        return """
                User-agent: *
                Allow: /
                Disallow: /admin/

                Sitemap: %s/sitemap.xml
                """.formatted(appProperties.siteUrl());
    }
}
