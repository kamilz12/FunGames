package com.zpwj.fungames.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Service
public class GenreRestService {
    private static final TypeReference<List<Genres>> GENRES_LIST_TYPE = new TypeReference<List<Genres>>() {
    };
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<Map<String, Object>>() {
    };

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String baseUrl = "http://localhost:8080/api/genres";

    public List<Genres> getAll() throws Exception {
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

            if (responseBody.trim().startsWith("[")) {
                return objectMapper.readValue(responseBody, GENRES_LIST_TYPE);
            } else {
                Map<String, Object> pageResponse = objectMapper.readValue(responseBody, MAP_TYPE);
                if (pageResponse.containsKey("content")) {
                    return objectMapper.convertValue(pageResponse.get("content"), GENRES_LIST_TYPE);
                } else {
                    return objectMapper.convertValue(pageResponse, GENRES_LIST_TYPE);
                }
            }
        }

        String errorMsg = "Błąd pobierania gatunków. Status: " + response.statusCode();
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

    public Genres create(String name) throws Exception {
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
            return objectMapper.readValue(response.body(), Genres.class);
        }
        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd tworzenia gatunku"));
    }

    public Genres update(Long id, String name) throws Exception {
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
            return objectMapper.readValue(response.body(), Genres.class);
        }
        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd aktualizacji gatunku"));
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
            throw new RuntimeException(error.getOrDefault("error", "Błąd usuwania gatunku"));
        }
    }


    public Map<String, Object> importGenresFromFile(java.io.InputStream inputStream, String fileName) throws Exception {
        String token = SecurityContextHolder.getToken();
        if (token == null) {
            throw new RuntimeException("Brak tokenu autoryzacyjnego. Zaloguj się ponownie.");
        }

        byte[] fileBytes = inputStream.readAllBytes();

        String boundary = "----formdata-vaadin-" + System.currentTimeMillis();
        StringBuilder formData = new StringBuilder();
        formData.append("--").append(boundary).append("\r\n");
        formData.append("Content-Disposition: form-data; name=\"file\"; filename=\"").append(fileName).append("\"\r\n");
        formData.append("Content-Type: application/json\r\n");
        formData.append("\r\n");
        formData.append(new String(fileBytes, "UTF-8"));
        formData.append("\r\n");
        formData.append("--").append(boundary).append("--\r\n");

        byte[] postData = formData.toString().getBytes("UTF-8");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/import"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .header("Authorization", "Bearer " + token)
                .POST(HttpRequest.BodyPublishers.ofByteArray(postData))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            return objectMapper.readValue(response.body(), new TypeReference<Map<String, Object>>() {
            });
        }

        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd importu gatunków"));
    }
}

