package com.test.serverapp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        String type,
        long accessTokenExpiration,
        long refreshTokenExpiration
) {
}
