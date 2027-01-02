package com.salaflow.auth;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.salaflow.access.SchoolAccess;
import com.salaflow.access.SchoolAction;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("keycloak-local & school-local & dashboard-local")
class DashboardController {
    static final String ACCOUNT = "dashboard.account";
    private static final List<School> DIRECTORY = List.of(
            new School(new UUID(0, 1), new Label("សាលាឈូក", "Lotus School")),
            new School(new UUID(0, 2), new Label("សាលាអរុណរះ", "Sunrise School")));

    private final SessionIdentity identity;
    private final SchoolAccess access;

    DashboardController(SessionIdentity identity, SchoolAccess access) {
        this.identity = identity;
        this.access = access;
    }

    @GetMapping("/api/me")
    ResponseEntity<?> me(Authentication auth, HttpServletRequest request, HttpServletResponse response,
            CsrfToken csrf) {
        return authenticated(auth, request, response, (account, subject) -> {
            var choices = new ArrayList<School>();
            for (var school : DIRECTORY) {
                if (access.activeMember(subject, school.id())) {
                    choices.add(school);
                }
            }
            return ResponseEntity.ok(new Account(account, new Label("គណនីគំរូ", "Demo account"),
                    choices, csrf.getToken(), request.getSession(false).getMaxInactiveInterval()));
        });
    }

    @GetMapping("/api/schools/{schoolId}/context")
    ResponseEntity<?> context(@PathVariable String schoolId, Authentication auth,
            HttpServletRequest request, HttpServletResponse response) {
        return authenticated(auth, request, response, (account, subject) -> {
            for (var school : DIRECTORY) {
                if (school.id().toString().equals(schoolId)) {
                    var actions = access.navigation(subject, school.id());
                    if (actions.isPresent()) {
                        return ResponseEntity.ok(new Context(account, school, links(actions.get())));
                    }
                }
            }
            return failure(404, "NOT_FOUND");
        });
    }

    // Menu hints only. No identifiers of learners, assignments or other targets leave the access module.
    static Set<String> links(Set<SchoolAction> actions) {
        var links = new java.util.TreeSet<String>();
        for (var action : actions) {
            switch (action) {
                case MANAGE_ENROLLMENT -> links.addAll(List.of("students", "classes"));
                case MANAGE_STAFF -> links.add("teachers");
                case RECORD_ATTENDANCE, REVIEW_ATTENDANCE -> links.add("attendance");
                case REVIEW_OUTCOMES, READ_LINKED, READ_OWN -> links.add("reports");
                case MANAGE_SETTINGS, RECORD_MARK -> { /* No matching section yet. */ }
            }
        }
        return Set.copyOf(links);
    }

    private ResponseEntity<?> authenticated(Authentication auth, HttpServletRequest request,
            HttpServletResponse response, Lookup lookup) {
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute(ACCOUNT) instanceof UUID account)
                || !identity.active(auth, request, response)) {
            return failure(401, "AUTHENTICATION_REQUIRED");
        }
        try {
            return lookup.run(account, UUID.fromString(auth.getName()));
        } catch (SQLException unavailable) {
            return failure(503, "ACCESS_UNAVAILABLE");
        }
    }

    private ResponseEntity<Failure> failure(int status, String code) {
        return ResponseEntity.status(status).body(new Failure(code, UUID.randomUUID()));
    }

    @FunctionalInterface
    private interface Lookup {
        ResponseEntity<?> run(UUID account, UUID subject) throws SQLException;
    }

    private record Label(String km, String en) {}
    private record School(UUID id, Label label) {}
    private record Account(UUID id, Label label, List<School> schools, String csrf, int idleSeconds) {}
    private record Context(UUID accountId, School school, Set<String> capabilities) {}
    private record Failure(String code, UUID correlationId) {}
}
