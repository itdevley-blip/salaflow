package com.salaflow.auth;

import java.time.Duration;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizationContext;
import org.springframework.security.oauth2.client.RefreshTokenOAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.WebUtils;

@RestController
@Profile("keycloak-local")
class BrowserSession {

    private final HttpSessionOAuth2AuthorizedClientRepository clients;
    private final JwtDecoder decoder;
    private final RefreshTokenOAuth2AuthorizedClientProvider refresh = new RefreshTokenOAuth2AuthorizedClientProvider();

    BrowserSession(HttpSessionOAuth2AuthorizedClientRepository clients, JwtDecoder decoder) {
        this.clients = clients;
        this.decoder = decoder;
        refresh.setClockSkew(Duration.ofSeconds(2));
    }

    @GetMapping(value = "/auth/", produces = "text/html;charset=UTF-8")
    String page(Authentication auth, HttpServletRequest request, HttpServletResponse response, CsrfToken csrf) {
        String header = """
                <!doctype html><html lang="km"><meta charset="utf-8">
                <meta name="viewport" content="width=device-width,initial-scale=1">
                <title>SalaFlow</title><main><h1>SalaFlow</h1>
                """;
        String login = "<a href='/auth/login/keycloak'>ចូលប្រើ / Sign in</a></main></html>";
        if (request.getParameter("incomplete") != null) {
            return header + "<p>មិនអាចបញ្ជាក់ការចាកចេញពី Keycloak / Keycloak logout unconfirmed</p>" + login;
        }
        if (auth == null) {
            return header + (request.getParameter("failed") == null ? ""
                    : "<p>ចូលប្រើមិនបានសម្រេច / Sign-in failed</p>") + login;
        }
        var session = request.getSession(false);
        if (session == null) {
            return header + login;
        }
        // Keycloak permits each refresh token to be consumed only once.
        synchronized (WebUtils.getSessionMutex(session)) {
            if (!active(auth, request, response)) {
                SecurityContextHolder.clearContext();
                session.invalidate();
                return header + login;
            }
            return header + """
                    <form method="post" action="/auth/logout">
                    <input type="hidden" name="_csrf" value="%s">
                    <button>ចាកចេញ / Sign out</button></form></main></html>
                    """.formatted(csrf.getToken());
        }
    }

    private boolean active(Authentication auth, HttpServletRequest request, HttpServletResponse response) {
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

    void end(HttpServletRequest request, HttpServletResponse response, Authentication auth) {
        var session = request.getSession(false);
        if (auth == null || session == null) {
            return;
        }
        synchronized (WebUtils.getSessionMutex(session)) {
            var client = clients.loadAuthorizedClient("keycloak", auth, request);
            if (client == null || client.getRefreshToken() == null) {
                request.setAttribute("logoutFailed", true);
                return;
            }
            var form = new LinkedMultiValueMap<String, String>();
            form.add("client_id", client.getClientRegistration().getClientId());
            form.add("refresh_token", client.getRefreshToken().getTokenValue());
            try {
                RestClient.create().post().uri(SecurityConfiguration.ISSUER + "/protocol/openid-connect/logout")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body(form).retrieve().toBodilessEntity();
            } catch (RestClientException failure) {
                // Spring must still invalidate the local session.
                request.setAttribute("logoutFailed", true);
            }
        }
    }
}
