package com.salaflow.auth;

import java.util.UUID;

import jakarta.servlet.http.Cookie;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.ClientRegistrations;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.util.HttpSessionMutexListener;

@Configuration(proxyBeanMethods = false)
@Profile("keycloak-local")
class BrowserSecurity {

    private static final String DASHBOARD = "http://localhost:3000/app";
    private final boolean dashboard;

    BrowserSecurity(Environment environment) {
        dashboard = environment.matchesProfiles("school-local & dashboard-local");
    }

    @Bean
    ClientRegistrationRepository registrations() {
        var client = ClientRegistrations.fromIssuerLocation(SecurityConfiguration.ISSUER)
                .registrationId("keycloak")
                .clientId("salaflow-check")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .scope("openid")
                .redirectUri(dashboard ? "http://localhost:3000/auth/callback/keycloak"
                        : "http://localhost:8090/auth/callback/keycloak")
                .build();
        return new InMemoryClientRegistrationRepository(client);
    }

    @Bean
    HttpSessionMutexListener sessionMutex() {
        return new HttpSessionMutexListener();
    }

    @Bean
    HttpSessionOAuth2AuthorizedClientRepository clients() {
        return new HttpSessionOAuth2AuthorizedClientRepository();
    }

    @Bean
    @Order(2)
    SecurityFilterChain browser(HttpSecurity http, BrowserSession sessions,
            HttpSessionOAuth2AuthorizedClientRepository clients) throws Exception {
        if (dashboard) {
            http.securityMatcher("/auth/**", "/api/me", "/api/schools/*/context");
        } else {
            http.securityMatcher("/auth/**");
        }
        return http
                .authorizeHttpRequests(a -> a.requestMatchers("/auth/", "/auth/login/keycloak",
                        "/auth/callback/keycloak").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/access/provision", "/auth/access/*/*/*",
                                "/api/me", "/api/schools/*/context").authenticated()
                        .anyRequest().denyAll())
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((req, res, denied) -> res.setStatus(403)))
                .requestCache(c -> c.disable())
                .headers(headers -> headers.addHeaderWriter((req, res) ->
                        res.setHeader("Cache-Control", "private, no-store")))
                .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
                .oauth2Login(o -> o.authorizedClientRepository(clients)
                        .loginPage("/auth/")
                        .authorizationEndpoint(e -> e.baseUri("/auth/login"))
                        .redirectionEndpoint(e -> e.baseUri("/auth/callback/*"))
                        .successHandler((request, response, auth) -> {
                            if (dashboard) {
                                request.getSession().setAttribute(DashboardController.ACCOUNT, UUID.randomUUID());
                            }
                            response.sendRedirect(dashboard ? DASHBOARD : "/auth/");
                        })
                        .failureUrl(dashboard ? DASHBOARD + "?failed" : "/auth/?failed"))
                .logout(l -> l.logoutUrl("/auth/logout")
                        .addLogoutHandler(sessions::end)
                        .logoutSuccessHandler((request, response, auth) -> {
                            Cookie cookie = new Cookie("__Host-SalaFlow", "");
                            cookie.setPath("/");
                            cookie.setSecure(true);
                            cookie.setHttpOnly(true);
                            cookie.setMaxAge(0);
                            response.addCookie(cookie);
                            if (dashboard) {
                                response.setStatus(request.getAttribute("logoutFailed") == null ? 204 : 502);
                                return;
                            }
                            response.sendRedirect(request.getAttribute("logoutFailed") == null
                                    ? "/auth/" : "/auth/?incomplete");
                        }))
                .build();
    }
}
