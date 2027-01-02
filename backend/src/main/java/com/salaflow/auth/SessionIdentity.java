package com.salaflow.auth;

import java.time.Duration;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizationContext;
import org.springframework.security.oauth2.client.RefreshTokenOAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.WebUtils;

@Component
@Profile("keycloak-local")
class SessionIdentity {
    private final HttpSessionOAuth2AuthorizedClientRepository clients;
    private final JwtDecoder decoder;
    private final RefreshTokenOAuth2AuthorizedClientProvider refresh = new RefreshTokenOAuth2AuthorizedClientProvider();

    SessionIdentity(HttpSessionOAuth2AuthorizedClientRepository clients, JwtDecoder decoder) {
        this.clients = clients;
        this.decoder = decoder;
        refresh.setClockSkew(Duration.ofSeconds(2));
    }

    boolean active(Authentication auth, HttpServletRequest request, HttpServletResponse response) {
        var session = request.getSession(false);
        if (auth == null || session == null) {
            return false;
        }
        // Keycloak permits each refresh token to be consumed only once.
        synchronized (WebUtils.getSessionMutex(session)) {
            if (validate(auth, request, response)) {
                return true;
            }
            SecurityContextHolder.clearContext();
            session.invalidate();
            return false;
        }
    }

    private boolean validate(Authentication auth, HttpServletRequest request, HttpServletResponse response) {
        var client = clients.loadAuthorizedClient("keycloak", auth, request);
        if (client == null) {
            return false;
        }
        try {
            var renewed = refresh.authorize(OAuth2AuthorizationContext.withAuthorizedClient(client)
                    .principal(auth).build());
            if (renewed != null) {
                clients.saveAuthorizedClient(renewed, auth, request, response);
                client = renewed;
            }
            return auth.getName().equals(decoder.decode(client.getAccessToken().getTokenValue()).getSubject());
        } catch (OAuth2AuthorizationException | JwtException | RestClientException failure) {
            return false;
        }
    }
}
