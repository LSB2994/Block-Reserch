package com.app.blockreserch.auth.infrastructure.web;

import com.app.blockreserch.auth.infrastructure.security.SecurityUser;
import com.app.blockreserch.auth.infrastructure.web.dto.MeResponseDto;
import com.app.blockreserch.auth.infrastructure.web.mapper.AuthWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "User", description = "Authenticated user operations")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    @GetMapping("/me")
    @Operation(summary = "Current authenticated user's profile")
    @ApiResponse(responseCode = "200", description = "Profile returned")
    @ApiResponse(responseCode = "401", description = "Missing or invalid access token")
    public MeResponseDto me(@AuthenticationPrincipal SecurityUser principal) {
        return AuthWebMapper.toDto(principal.domainUser());
    }

    @GetMapping("/admin/ping")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin-only health ping")
    @ApiResponse(responseCode = "200", description = "pong from admin")
    @ApiResponse(responseCode = "403", description = "Caller is not an admin")
    public String adminPing() { return "pong from admin"; }
}
