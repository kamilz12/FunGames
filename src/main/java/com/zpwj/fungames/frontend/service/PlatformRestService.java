package com.zpwj.fungames.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Service
public class PlatformRestService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String baseUrl = "http://localhost:8080/api/platforms";

    public List<Platforms> getAll() throws Exception {
        String token = SecurityContextHolder.getToken();
        if (token == null) {
            throw new RuntimeException("Brak tokenu autoryzacyjnego. Zaloguj się ponownie.");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            String responseBody = response.body();

            // Sprawdź czy response zaczyna się od '[' (tablica) czy '{' (obiekt)
            if (responseBody.trim().startsWith("[")) {
                // Bezpośrednia tablica platform
                return objectMapper.readValue(responseBody, new TypeReference<List<Platforms>>() {});
            } else {
                // Format stronicowany lub opakowany
                Map<String, Object> pageResponse = objectMapper.readValue(responseBody, Map.class);
                if (pageResponse.containsKey("content")) {
                    return objectMapper.convertValue(pageResponse.get("content"), new TypeReference<List<Platforms>>() {});
                } else {
                    // Może być opakowane w inne pole
                    return objectMapper.convertValue(pageResponse, new TypeReference<List<Platforms>>() {});
                }
            }
        }

        // Dodaj więcej informacji o błędzie
        String errorMsg = "Błąd pobierania platform. Status: " + response.statusCode();
        if (response.body() != null && !response.body().isEmpty()) {
            try {
                Map<String, Object> errorResponse = objectMapper.readValue(response.body(), Map.class);
                if (errorResponse.containsKey("message")) {
                    errorMsg += ". " + errorResponse.get("message");
                } else if (errorResponse.containsKey("error")) {
                    errorMsg += ". " + errorResponse.get("error");
                }
            } catch (Exception e) {
                errorMsg += ". Response: " + response.body();
            }
        }
        throw new RuntimeException(errorMsg);
    }

    public List<Platforms> getAllForGames() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/for-games"))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), new TypeReference<List<Platforms>>() {});
        }
        throw new RuntimeException("Błąd pobierania platform");
    }

    public Platforms create(String name) throws Exception {
        Map<String, String> body = Map.of("name", name);
        String jsonBody = objectMapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            return objectMapper.readValue(response.body(), Platforms.class);
        }
        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd tworzenia platformy"));
    }

    public Platforms update(Long id, String name) throws Exception {
        Map<String, String> body = Map.of("name", name);
        String jsonBody = objectMapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + id))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), Platforms.class);
        }
        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd aktualizacji platformy"));
    }

    public void delete(Long id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + id))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
            throw new RuntimeException(error.getOrDefault("error", "Błąd usuwania platformy"));
        }
    }
}

