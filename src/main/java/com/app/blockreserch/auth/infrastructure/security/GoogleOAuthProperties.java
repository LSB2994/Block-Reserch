package com.app.blockreserch.auth.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param clientId the OAuth 2.0 client ID registered in Google Cloud Console.
 *                 Google's id_tokens must have this value as their {@code aud} claim.
 */
@ConfigurationProperties(prefix = "app.oauth.google")
public record GoogleOAuthProperties(String clientId) {}
