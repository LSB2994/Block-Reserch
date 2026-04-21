package com.app.blockreserch.auth.infrastructure.web;

import com.app.blockreserch.auth.domain.port.in.LoginUseCase;
import com.app.blockreserch.auth.domain.port.in.LogoutUseCase;
import com.app.blockreserch.auth.domain.port.in.OAuthLoginUseCase;
import com.app.blockreserch.auth.domain.port.in.RefreshTokensUseCase;
import com.app.blockreserch.auth.domain.port.in.RegisterUseCase;
import com.app.blockreserch.auth.infrastructure.web.dto.*;
import com.app.blockreserch.auth.infrastructure.web.mapper.AuthWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Driving (inbound) adapter — exposes the auth use cases over HTTP.
 *
 * <p>Depends on use-case in-ports, never on the concrete {@code *Service} classes.
 * That is what lets us decorate (tracing, rate-limiting, audit) or replace any
 * use case without touching this controller.
 *
 * <p>All endpoints here are {@code permitAll} in {@code SecurityConfig}; the
 * auth itself is the business logic of these handlers.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register, sign in (credential or Google), refresh, logout")
public class AuthController {

    private final RegisterUseCase registerUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokensUseCase refreshUseCase;
    private final LogoutUseCase logoutUseCase;
    private final OAuthLoginUseCase oauthLoginUseCase;

    public AuthController(RegisterUseCase registerUseCase,
                          LoginUseCase loginUseCase,
                          RefreshTokensUseCase refreshUseCase,
                          LogoutUseCase logoutUseCase,
                          OAuthLoginUseCase oauthLoginUseCase) {
        this.registerUseCase = registerUseCase;
        this.loginUseCase = loginUseCase;
        this.refreshUseCase = refreshUseCase;
        this.logoutUseCase = logoutUseCase;
        this.oauthLoginUseCase = oauthLoginUseCase;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new account", description = "Creates a LOCAL account and returns an access/refresh pair.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created, tokens issued"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "409", description = "Email already registered")
    })
    public TokenResponseDto register(@Valid @RequestBody RegisterRequestDto body) {
        return AuthWebMapper.toDto(registerUseCase.register(AuthWebMapper.toCommand(body)));
    }

    @PostMapping("/login")
    @Operation(summary = "Sign in with email and password")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authenticated, tokens issued"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public TokenResponseDto login(@Valid @RequestBody LoginRequestDto body) {
        return AuthWebMapper.toDto(loginUseCase.login(AuthWebMapper.toCommand(body)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate tokens",
            description = "Trades a refresh token for a new pair. The presented refresh token is revoked; reuse triggers a family-wide kill.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "New pair issued"),
            @ApiResponse(responseCode = "401", description = "Refresh token invalid, expired or revoked")
    })
    public TokenResponseDto refresh(@Valid @RequestBody RefreshRequestDto body) {
        return AuthWebMapper.toDto(refreshUseCase.refresh(AuthWebMapper.toRefreshCommand(body)));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke a refresh token",
            description = "Idempotent. The access token remains valid until natural expiry.")
    @ApiResponse(responseCode = "204", description = "Logged out")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequestDto body) {
        logoutUseCase.logout(AuthWebMapper.toLogoutCommand(body));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/oauth/google")
    @Operation(summary = "Sign in with a Google ID token",
            description = "Client obtains an id_token from Google's sign-in flow and posts it here. We verify aud, iss and email_verified, then issue our own access/refresh pair.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Verified, tokens issued"),
            @ApiResponse(responseCode = "401", description = "ID token invalid or email not verified")
    })
    public TokenResponseDto loginWithGoogle(@Valid @RequestBody GoogleLoginRequestDto body) {
        return AuthWebMapper.toDto(
                oauthLoginUseCase.loginWithGoogle(AuthWebMapper.toCommand(body)));
    }
}
