package com.salaflow.auth;

import java.sql.SQLException;
import java.util.UUID;

import com.salaflow.access.SchoolAccess;
import com.salaflow.access.SchoolAction;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** An authenticated decision probe. It neither executes the action nor issues a capability. */
@RestController
@Profile("keycloak-local & school-local")
class AccessController {
    private final SessionIdentity identity;
    private final SchoolAccess access;

    AccessController(SessionIdentity identity, SchoolAccess access) {
        this.identity = identity;
        this.access = access;
    }

    @GetMapping("/auth/access/provision")
    ResponseEntity<?> provision(Authentication auth, HttpServletRequest request, HttpServletResponse response) {
        return decide(auth, request, response, access::mayProvision);
    }

    @GetMapping("/auth/access/{school}/{action}/{target}")
    ResponseEntity<?> school(@PathVariable String school, @PathVariable String action, @PathVariable String target,
            Authentication auth, HttpServletRequest request, HttpServletResponse response) {
        return decide(auth, request, response, subject ->
                access.permits(subject, identifier(school), SchoolAction.valueOf(action), identifier(target)));
    }

    private ResponseEntity<?> decide(Authentication auth, HttpServletRequest request,
            HttpServletResponse response, Decision decision) {
        if (!identity.active(auth, request, response)) {
            return failure(401, "AUTHENTICATION_REQUIRED");
        }
        try {
            if (decision.allowed(identifier(auth.getName()))) {
                return ResponseEntity.noContent().build();
            }
            return failure(404, "NOT_FOUND");
        } catch (IllegalArgumentException invalid) {
            return failure(400, "INVALID_REQUEST");
        } catch (SQLException unavailable) {
            return failure(503, "ACCESS_UNAVAILABLE");
        }
    }

    private UUID identifier(String input) {
        UUID id = UUID.fromString(input);
        if (!id.toString().equalsIgnoreCase(input)) {
            throw new IllegalArgumentException("Invalid identifier");
        }
        return id;
    }

    private ResponseEntity<Failure> failure(int status, String code) {
        return ResponseEntity.status(status).body(new Failure(code, UUID.randomUUID()));
    }

    private record Failure(String code, UUID correlationId) {
    }

    @FunctionalInterface
    private interface Decision {
        boolean allowed(UUID subject) throws SQLException;
    }
}
