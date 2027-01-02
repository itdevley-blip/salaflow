package com.salaflow;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SalaFlowApplicationTests {

    @LocalServerPort
    private int port;

    @Test
    void healthReportsOnlyTheOverallStatus() throws Exception {
        var response = get("/actuator/health");

        assertEquals(200, response.statusCode());
        JSONAssert.assertEquals("{\"status\":\"UP\"}", response.body(), true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/actuator", "/actuator/env", "/actuator/configprops", "/actuator/metrics", "/api/auth/status",
            "/auth/", "/auth/login/keycloak", "/auth/callback/keycloak", "/auth/logout",
            "/api/me", "/api/schools/1/context", "/auth/access/provision", "/auth/access/a/READ_OWN/b"})
    void privateAndLocalOnlyPathsAreNotExposedByDefault(String path) throws Exception {
        assertEquals(404, get(path).statusCode());
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }
}
