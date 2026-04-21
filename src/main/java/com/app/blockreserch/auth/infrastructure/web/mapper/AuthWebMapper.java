package com.app.blockreserch.auth.infrastructure.web.mapper;

import com.app.blockreserch.auth.domain.model.TokenPair;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.domain.port.in.LoginUseCase;
import com.app.blockreserch.auth.domain.port.in.LogoutUseCase;
import com.app.blockreserch.auth.domain.port.in.OAuthLoginUseCase;
import com.app.blockreserch.auth.domain.port.in.RefreshTokensUseCase;
import com.app.blockreserch.auth.domain.port.in.RegisterUseCase;
import com.app.blockreserch.auth.infrastructure.web.dto.*;

public final class AuthWebMapper {
    private AuthWebMapper() {}

    public static RegisterUseCase.Command toCommand(RegisterRequestDto d) {
        return new RegisterUseCase.Command(d.email(), d.password(), d.fullName());
    }
    public static LoginUseCase.Command toCommand(LoginRequestDto d) {
        return new LoginUseCase.Command(d.email(), d.password());
    }
    public static RefreshTokensUseCase.Command toRefreshCommand(RefreshRequestDto d) {
        return new RefreshTokensUseCase.Command(d.refreshToken());
    }
    public static LogoutUseCase.Command toLogoutCommand(RefreshRequestDto d) {
        return new LogoutUseCase.Command(d.refreshToken());
    }
    public static OAuthLoginUseCase.GoogleCommand toCommand(GoogleLoginRequestDto d) {
        return new OAuthLoginUseCase.GoogleCommand(d.idToken());
    }

    public static TokenResponseDto toDto(TokenPair p) {
        return new TokenResponseDto(p.accessToken(), p.refreshToken(), "Bearer", p.accessTtlMs());
    }

    public static MeResponseDto toDto(User u) {
        return new MeResponseDto(u.id(), u.email().value(), u.fullName(), u.role());
    }
}
