package com.app.blockreserch.auth.infrastructure.web.dto;

import com.app.blockreserch.auth.domain.model.Role;

public record MeResponseDto(Long id, String email, String fullName, Role role) {}
