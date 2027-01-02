package com.salaflow.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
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
    private final SessionIdentity identity;

    BrowserSession(HttpSessionOAuth2AuthorizedClientRepository clients, SessionIdentity identity) {
        this.clients = clients;
        this.identity = identity;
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
        if (!identity.active(auth, request, response)) {
            return header + login;
        }
        return header + """
                <form method="post" action="/auth/logout">
                <input type="hidden" name="_csrf" value="%s">
                <button>ចាកចេញ / Sign out</button></form></main></html>
                """.formatted(csrf.getToken());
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
