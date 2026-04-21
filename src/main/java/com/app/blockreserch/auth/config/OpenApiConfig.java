package com.app.blockreserch.auth.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger configuration.
 *
 * <p>Declares a global <b>bearerAuth</b> scheme so the Swagger UI "Authorize"
 * dialog accepts a JWT and attaches it to every request that requires auth.
 *
 * <p>Swagger UI  → {@code http://localhost:8080/swagger-ui.html}
 * <br>OpenAPI JSON → {@code http://localhost:8080/v3/api-docs}
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI authApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("block-reserch Auth API")
                        .description("JWT auth: credential (email+password) and Google OAuth2.")
                        .version("v1")
                        .license(new License().name("Proprietary")))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME,
                        new SecurityScheme()
                                .name(BEARER_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste the access token returned from /api/auth/login, /register, /refresh or /oauth/google.")
                ));
    }
}
