package com.app.blockreserch.auth.infrastructure.web.dto;

public record TokenResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInMs
) {}
