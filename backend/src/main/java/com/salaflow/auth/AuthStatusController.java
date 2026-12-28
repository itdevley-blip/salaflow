package com.salaflow.auth;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("keycloak-local")
class AuthStatusController {

    static final String PATH = "/api/auth/status";

    @GetMapping(PATH)
    Map<String, Boolean> status() {
        return Map.of("authenticated", true);
    }
}
