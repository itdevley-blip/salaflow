package com.salaflow.auth;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessTokensTests {

    private static final String ISSUER = "https://issuer.example.invalid/realms/check";
    private final Instant now = Instant.now();

    @Test
    void acceptsExpectedClaims() {
        assertFalse(invalid(token()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"iss", "aud", "exp", "sub", "azp", "typ"})
    void deniesMissingRequiredClaims(String name) {
        assertTrue(invalid(token().claims(claims -> claims.remove(name))));
    }

    @Test
    void deniesUntrustedIssuer() {
        assertTrue(invalid(token().issuer("https://other.example.invalid")));
    }

    @Test
    void deniesAnotherAudience() {
        assertTrue(invalid(token().audience(List.of("other-api"))));
    }

    @Test
    void deniesAnotherClient() {
        assertTrue(invalid(token().claim("azp", "another-client")));
    }

    @Test
    void deniesIdentityTokens() {
        assertTrue(invalid(token().claim("typ", "ID")));
    }

    @Test
    void deniesExpiredTokensWithoutClockLeeway() {
        assertTrue(invalid(token().expiresAt(now.minusSeconds(1))));
    }

    @Test
    void deniesTokensBeforeValidityStarts() {
        assertTrue(invalid(token().notBefore(now.plusSeconds(10))));
    }

    private boolean invalid(Jwt.Builder builder) {
        return AccessTokens.validators(ISSUER).validate(builder.build()).hasErrors();
    }

    private Jwt.Builder token() {
        return Jwt.withTokenValue("synthetic")
                .header("alg", "RS256")
                .issuer(ISSUER)
                .subject("synthetic-subject")
                .audience(List.of("salaflow-api"))
                .issuedAt(now.minusSeconds(10))
                .expiresAt(now.plusSeconds(30))
                .claim("azp", "salaflow-check")
                .claim("typ", "Bearer");
    }
}
