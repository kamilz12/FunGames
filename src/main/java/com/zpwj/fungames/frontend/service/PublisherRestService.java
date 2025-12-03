package com.zpwj.fungames.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Publisher;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Service
public class PublisherRestService {
    private static final TypeReference<List<Publisher>> PUBLISHER_LIST_TYPE = new TypeReference<List<Publisher>>() {
    };

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String baseUrl = "http://localhost:8080/api/publishers";

    public List<Publisher> getAll() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), PUBLISHER_LIST_TYPE);
        }
        throw new RuntimeException("Błąd pobierania wydawców");
    }

    public List<Publisher> getAllForGames() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/for-games"))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), PUBLISHER_LIST_TYPE);
        }
        throw new RuntimeException("Błąd pobierania wydawców");
    }

    public Publisher create(String name) throws Exception {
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
            return objectMapper.readValue(response.body(), Publisher.class);
        }
        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd tworzenia wydawcy"));
    }

    public Publisher update(Long id, String name) throws Exception {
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
            return objectMapper.readValue(response.body(), Publisher.class);
        }
        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd aktualizacji wydawcy"));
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
            throw new RuntimeException(error.getOrDefault("error", "Błąd usuwania wydawcy"));
        }
    }
}
