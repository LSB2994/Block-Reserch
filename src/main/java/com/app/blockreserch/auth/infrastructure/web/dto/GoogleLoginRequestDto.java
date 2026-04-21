package com.app.blockreserch.auth.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record GoogleLoginRequestDto(@NotBlank String idToken) {}
