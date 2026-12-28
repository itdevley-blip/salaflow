package com.salaflow.auth;

import java.time.Duration;

import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtAudienceValidator;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;

final class AccessTokens {

    static final String AUDIENCE = "salaflow-api";

    private AccessTokens() {
    }

    static JwtDecoder decoder(String issuer, OpaqueTokenIntrospector introspector) {
        var jwt = NimbusJwtDecoder.withJwkSetUri(issuer + "/protocol/openid-connect/certs")
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        jwt.setJwtValidator(validators(issuer));
        return token -> {
            Jwt verified = jwt.decode(token);
            // A valid signature alone cannot tell us that the user logged out.
            try {
                var active = introspector.introspect(token);
                if (!verified.getSubject().equals(active.getAttribute("sub"))) {
                    throw new BadJwtException("Inconsistent token subject");
                }
            } catch (OAuth2IntrospectionException unavailable) {
                throw new BadJwtException("Unable to confirm an active session");
            }
            return verified;
        };
    }

    static OAuth2TokenValidator<Jwt> validators(String issuer) {
        var timestamps = new JwtTimestampValidator(Duration.ZERO);
        timestamps.setAllowEmptyExpiryClaim(false);
        return JwtValidators.createDefaultWithValidators(
                timestamps,
                new JwtIssuerValidator(issuer),
                new JwtAudienceValidator(AUDIENCE),
                new JwtClaimValidator<String>("typ", "Bearer"::equals),
                new JwtClaimValidator<String>("azp", "salaflow-check"::equals),
                new JwtClaimValidator<String>("sub", subject -> subject != null && !subject.isBlank()));
    }
}
