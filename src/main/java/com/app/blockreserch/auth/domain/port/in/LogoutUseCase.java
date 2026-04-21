package com.app.blockreserch.auth.domain.port.in;

/**
 * Driving (inbound) port for ending a session.
 * <p>Idempotent: an unknown or already-revoked token is a no-op.
 * <p>Note: in a stateless-JWT design this only revokes the refresh token.
 * The currently-issued access token remains valid until its (short) TTL
 * expires. Instant revocation would require a {@code jti} denylist.
 */
public interface LogoutUseCase {

    void logout(Command cmd);

    record Command(String refreshToken) {}
}
