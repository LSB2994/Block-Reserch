package com.app.blockreserch.auth.infrastructure.security;

import com.app.blockreserch.auth.domain.model.TokenType;
import com.app.blockreserch.auth.domain.port.out.TokenIssuer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Runs once per request; reads the {@code Authorization: Bearer …} header,
 * validates the JWT, and populates {@link SecurityContextHolder} so downstream
 * Spring Security machinery (authorizeHttpRequests, {@code @PreAuthorize},
 * {@code @AuthenticationPrincipal}) sees the user as authenticated.
 *
 * <h3>Behavior</h3>
 * <ul>
 *   <li>Missing/non-Bearer header → pass-through unauthenticated (the
 *       {@code permitAll} rules still apply; other rules will return 401/403).</li>
 *   <li>Parse failure (bad signature, wrong issuer, expired) → context cleared;
 *       request continues so the filter chain returns a uniform 401.</li>
 *   <li>Token with {@code typ != access} → ignored. Refresh tokens must never
 *       authenticate API calls; that is why {@code /refresh} has its own endpoint.</li>
 * </ul>
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private final TokenIssuer tokenIssuer;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(TokenIssuer tokenIssuer, UserDetailsService userDetailsService) {
        this.tokenIssuer = tokenIssuer;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse res,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String header = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            chain.doFilter(req, res);
            return;
        }
        String token = header.substring(BEARER.length());
        try {
            var parsed = tokenIssuer.parse(token);
            if (parsed.type() == TokenType.ACCESS
                    && parsed.subject() != null
                    && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails details = userDetailsService.loadUserByUsername(parsed.subject());
                var auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (RuntimeException ignored) {
            SecurityContextHolder.clearContext();
        }
        chain.doFilter(req, res);
    }
}
