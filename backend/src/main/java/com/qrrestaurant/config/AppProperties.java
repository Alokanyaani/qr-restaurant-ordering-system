package com.qrrestaurant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, String frontendBaseUrl, String corsAllowedOrigins,
                            int customerSessionHours, String uploadDir) {
    public record Jwt(String secret, int accessMinutes, int refreshDays) {}
}
