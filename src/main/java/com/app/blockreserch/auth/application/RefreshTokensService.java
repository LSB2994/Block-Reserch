package com.app.blockreserch.auth.application;

import com.app.blockreserch.auth.domain.exception.InvalidTokenException;
import com.app.blockreserch.auth.domain.exception.UserNotFoundException;
import com.app.blockreserch.auth.domain.model.RefreshToken;
import com.app.blockreserch.auth.domain.model.TokenPair;
import com.app.blockreserch.auth.domain.model.TokenType;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.domain.port.in.RefreshTokensUseCase;
import com.app.blockreserch.auth.domain.port.out.RefreshTokenRepository;
import com.app.blockreserch.auth.domain.port.out.TokenIssuer;
import com.app.blockreserch.auth.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Use case: exchange a valid refresh token for a new pair.
 *
 * <h3>Hardening: rotation with reuse detection</h3>
 * <ol>
 *   <li><b>Cryptographic validation</b> — signature, issuer, expiry (via {@code TokenIssuer.parse}).</li>
 *   <li><b>Type check</b> — refuse access tokens sent to this endpoint.</li>
 *   <li><b>Server-side lookup</b> — the token must exist as a row; unknown → 401.</li>
 *   <li><b>Replay detection</b> — if the row is revoked/expired we call
 *       {@code revokeAllForUser(userId)}. Only an attacker would re-present an
 *       already-rotated token; the legitimate client has the new one. Killing the
 *       whole family forces re-login and contains the breach.</li>
 *   <li><b>Rotation</b> — on success the presented refresh is immediately revoked
 *       and a fresh pair is minted.</li>
 * </ol>
 */
@Service
public class RefreshTokensService implements RefreshTokensUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final TokenIssuer tokenIssuer;
    private final TokenIssuanceService tokenIssuance;

    public RefreshTokensService(RefreshTokenRepository refreshTokenRepository,
                                UserRepository userRepository,
                                TokenIssuer tokenIssuer,
                                TokenIssuanceService tokenIssuance) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.tokenIssuer = tokenIssuer;
        this.tokenIssuance = tokenIssuance;
    }

    @Override
    @Transactional
    public TokenPair refresh(Command cmd) {
        TokenIssuer.ParsedToken parsed;
        try {
            parsed = tokenIssuer.parse(cmd.refreshToken());
        } catch (RuntimeException ex) {
            throw new InvalidTokenException("unparseable or expired");
        }
        if (parsed.type() != TokenType.REFRESH) {
            throw new InvalidTokenException("not a refresh token");
        }

        RefreshToken stored = refreshTokenRepository.findByToken(cmd.refreshToken())
                .orElseThrow(() -> new InvalidTokenException("unknown refresh token"));

        if (!stored.isUsable(Instant.now())) {
            // Replay protection: if someone presents an already-revoked token, nuke the family.
            refreshTokenRepository.revokeAllForUser(stored.userId());
            throw new InvalidTokenException("refresh token revoked or expired");
        }

        refreshTokenRepository.save(stored.revoke()); // rotate

        User user = userRepository.findById(stored.userId())
                .orElseThrow(() -> new UserNotFoundException("id=" + stored.userId()));
        return tokenIssuance.issuePair(user);
    }
}
