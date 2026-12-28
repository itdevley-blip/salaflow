package com.salaflow.auth;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.introspection.SpringOpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {

    static final String ISSUER = "http://127.0.0.1:8180/realms/salaflow-local";

    @Bean
    @Profile("keycloak-local")
    JwtDecoder accessTokens(@Value("file:../.secrets/keycloak-api-secret") Resource secret) throws IOException {
        String clientSecret = secret.getContentAsString(StandardCharsets.UTF_8).strip();
        if (clientSecret.isBlank()) {
            throw new IllegalStateException("Missing local Keycloak client secret");
        }
        var introspector = SpringOpaqueTokenIntrospector
                .withIntrospectionUri(ISSUER + "/protocol/openid-connect/token/introspect")
                .clientId(AccessTokens.AUDIENCE)
                .clientSecret(clientSecret)
                .build();
        return AccessTokens.decoder(ISSUER, introspector);
    }

    @Bean
    @Order(1)
    @Profile("keycloak-local")
    SecurityFilterChain authenticationProbe(HttpSecurity http, JwtDecoder decoder) throws Exception {
        return http.securityMatcher(AuthStatusController.PATH)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, AuthStatusController.PATH).authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(server -> server
                        .jwt(jwt -> jwt.decoder(decoder))
                        .authenticationEntryPoint((request, response, failure) -> {
                            response.setHeader("WWW-Authenticate", "Bearer");
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        }))
                .build();
    }

    @Bean
    SecurityFilterChain publicHealth(HttpSecurity http) throws Exception {
        return http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                        .anyRequest().denyAll())
                .exceptionHandling(errors -> errors.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.NOT_FOUND)))
                .build();
    }
}
