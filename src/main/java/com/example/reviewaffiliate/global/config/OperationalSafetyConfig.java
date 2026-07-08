package com.example.reviewaffiliate.global.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class OperationalSafetyConfig implements ApplicationRunner {

    private final AppProperties appProperties;
    private final Environment environment;

    public OperationalSafetyConfig(AppProperties appProperties, Environment environment) {
        this.appProperties = appProperties;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!isProdProfile()) {
            return;
        }
        if ("admin".equals(appProperties.admin().username()) || "admin1234".equals(appProperties.admin().password())) {
            throw new IllegalStateException("Production profile cannot use default admin credentials.");
        }
        if (appProperties.siteUrl() == null || appProperties.siteUrl().contains("localhost")) {
            throw new IllegalStateException("Production profile requires SITE_URL to be a public HTTPS URL.");
        }
    }

    private boolean isProdProfile() {
        return Arrays.asList(environment.getActiveProfiles()).contains("prod");
    }
}
