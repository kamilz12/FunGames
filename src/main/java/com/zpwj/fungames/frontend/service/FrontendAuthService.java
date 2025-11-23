package com.zpwj.fungames.frontend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Request.AuthRequest;
import com.zpwj.fungames.Response.AuthResponse;
import com.zpwj.fungames.Request.RegisterRequest;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
public class FrontendAuthService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String baseUrl = "http://localhost:8080/api/auth";

    public AuthResponse login(AuthRequest request) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(request);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            AuthResponse authResponse = objectMapper.readValue(response.body(), AuthResponse.class);
            SecurityContextHolder.setToken(authResponse.token());
            SecurityContextHolder.setUsername(authResponse.username());
            SecurityContextHolder.setRoles(authResponse.roles());
            return authResponse;
        } else {
            Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
            throw new RuntimeException(error.getOrDefault("error", "Błąd logowania"));
        }
    }

    public void register(RegisterRequest request) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(request);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            Map<String, Object> result = objectMapper.readValue(response.body(), Map.class);
            String token = (String) result.get("token");
            SecurityContextHolder.setToken(token);
            SecurityContextHolder.setUsername(request.username());
        } else {
            Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
            throw new RuntimeException(error.getOrDefault("error", "Błąd rejestracji"));
        }
    }

    public void logout() {
        SecurityContextHolder.clear();
    }
}

