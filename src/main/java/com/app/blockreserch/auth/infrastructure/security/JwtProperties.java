package com.app.blockreserch.auth.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String secret,
        long accessTokenTtlMs,
        long refreshTokenTtlMs,
        String issuer
) {}
