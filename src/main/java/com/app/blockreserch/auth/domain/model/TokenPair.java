package com.app.blockreserch.auth.domain.model;

public record TokenPair(String accessToken, String refreshToken, long accessTtlMs) {}
