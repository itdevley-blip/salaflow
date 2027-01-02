package com.salaflow.auth;

import jakarta.servlet.http.Cookie;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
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

    @Bean
    ClientRegistrationRepository registrations() {
        var client = ClientRegistrations.fromIssuerLocation(SecurityConfiguration.ISSUER)
                .registrationId("keycloak")
                .clientId("salaflow-check")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .scope("openid")
                .redirectUri("http://localhost:8090/auth/callback/keycloak")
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
        return http.securityMatcher("/auth/**")
                .authorizeHttpRequests(a -> a.requestMatchers("/auth/", "/auth/login/keycloak",
                        "/auth/callback/keycloak").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/access/provision", "/auth/access/*/*/*").authenticated()
                        .anyRequest().denyAll())
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((req, res, denied) -> res.setStatus(403)))
                .requestCache(c -> c.disable())
                .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
                .oauth2Login(o -> o.authorizedClientRepository(clients)
                        .loginPage("/auth/")
                        .authorizationEndpoint(e -> e.baseUri("/auth/login"))
                        .redirectionEndpoint(e -> e.baseUri("/auth/callback/*"))
                        .defaultSuccessUrl("/auth/", true).failureUrl("/auth/?failed"))
                .logout(l -> l.logoutUrl("/auth/logout")
                        .addLogoutHandler(sessions::end)
                        .logoutSuccessHandler((request, response, auth) -> {
                            Cookie cookie = new Cookie("__Host-SalaFlow", "");
                            cookie.setPath("/");
                            cookie.setSecure(true);
                            cookie.setHttpOnly(true);
                            cookie.setMaxAge(0);
                            response.addCookie(cookie);
                            response.sendRedirect(request.getAttribute("logoutFailed") == null
                                    ? "/auth/" : "/auth/?incomplete");
                        }))
                .build();
    }
}
