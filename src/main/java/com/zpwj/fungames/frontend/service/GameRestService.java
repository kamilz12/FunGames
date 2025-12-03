package com.zpwj.fungames.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GameRestService {
    private static final TypeReference<List<Games>> GAMES_LIST_TYPE = new TypeReference<List<Games>>() {};
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<Map<String, Object>>() {};

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String baseUrl = "http://localhost:8080/api/games";

    @SuppressWarnings("unchecked")
    public List<Games> getAll() throws Exception {
        String token = SecurityContextHolder.getToken();
        if (token == null) {
            throw new RuntimeException("Brak tokenu autoryzacyjnego. Zaloguj się ponownie.");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "?size=1000"))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            String responseBody = response.body();

            if (responseBody.trim().startsWith("[")) {
                return objectMapper.readValue(responseBody, GAMES_LIST_TYPE);
            } else {
                Map<String, Object> pageResponse = objectMapper.readValue(responseBody, MAP_TYPE);
                return objectMapper.convertValue(pageResponse.get("content"), GAMES_LIST_TYPE);
            }
        }

        String errorMsg = "Błąd pobierania gier. Status: " + response.statusCode();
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

    public Games getById(Long id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + id))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), Games.class);
        }
        throw new RuntimeException("Błąd pobierania gry");
    }

    public List<Games> search(String title, Long genreId, Long platformId) throws Exception {
        StringBuilder urlBuilder = new StringBuilder(baseUrl + "?");

        if (title != null && !title.isEmpty()) {
            urlBuilder.append("title=").append(URLEncoder.encode(title, StandardCharsets.UTF_8)).append("&");
        }
        if (genreId != null) {
            urlBuilder.append("genreId=").append(genreId).append("&");
        }
        if (platformId != null) {
            urlBuilder.append("platformId=").append(platformId).append("&");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString()))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            String responseBody = response.body();

            if (responseBody.trim().startsWith("[")) {
                return objectMapper.readValue(responseBody, GAMES_LIST_TYPE);
            } else {
                Map<String, Object> pageResponse = objectMapper.readValue(responseBody, MAP_TYPE);
                return objectMapper.convertValue(pageResponse.get("content"), GAMES_LIST_TYPE);
            }
        }
        throw new RuntimeException("Błąd wyszukiwania gier");
    }

    public Games create(String title, String description, Integer releaseYear, Long genreId, Long platformId, Long publisherId) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("description", description);
        body.put("releaseYear", releaseYear);
        body.put("genreId", genreId);
        body.put("platformId", platformId);
        body.put("publisherId", publisherId);

        String jsonBody = objectMapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            return objectMapper.readValue(response.body(), Games.class);
        }
        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd tworzenia gry"));
    }

    public Games update(Long id, String title, String description, Integer releaseYear, Long genreId, Long platformId, Long publisherId) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("description", description);
        body.put("releaseYear", releaseYear);
        body.put("genreId", genreId);
        body.put("platformId", platformId);
        body.put("publisherId", publisherId);

        String jsonBody = objectMapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + id))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), Games.class);
        }
        Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
        throw new RuntimeException(error.getOrDefault("error", "Błąd aktualizacji gry"));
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
            throw new RuntimeException(error.getOrDefault("error", "Błąd usuwania gry"));
        }
    }

    public void addToLibrary(Long gameId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + gameId + "/add-to-library"))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 201) {
            Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
            throw new RuntimeException(error.getOrDefault("error", "Błąd dodawania gry do biblioteki"));
        }
    }

    public void removeFromLibrary(Long gameId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + gameId + "/remove-from-library"))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            Map<String, String> error = objectMapper.readValue(response.body(), Map.class);
            throw new RuntimeException(error.getOrDefault("error", "Błąd usuwania gry z biblioteki"));
        }
    }

    public List<Games> getMyGames() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/my-games"))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), new TypeReference<List<Games>>() {
            });
        }
        throw new RuntimeException("Błąd pobierania biblioteki gier");
    }

    public Map<String, Object> getGameRating(Long gameId) throws Exception {
        String token = SecurityContextHolder.getToken();
        if (token == null) {
            throw new RuntimeException("Brak tokenu autoryzacyjnego. Zaloguj się ponownie.");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + gameId + "/rate"))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), new TypeReference<Map<String, Object>>() {
            });
        }

        String errorMsg = "Błąd pobierania oceny gry. Status: " + response.statusCode();
        if (response.body() != null && !response.body().isEmpty()) {
            try {
                Map<String, Object> errorResponse = objectMapper.readValue(response.body(), Map.class);
                if (errorResponse.containsKey("error")) {
                    errorMsg += ". " + errorResponse.get("error");
                }
            } catch (Exception e) {
                errorMsg += ". Response: " + response.body();
            }
        }
        throw new RuntimeException(errorMsg);
    }

    public void exportGames(String customPath) throws Exception {
        String token = SecurityContextHolder.getToken();
        if (token == null) {
            throw new RuntimeException("Brak tokenu autoryzacyjnego. Zaloguj się ponownie.");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/export"))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

        if (response.statusCode() == 200) {
            String fileName = "games_export.json";
            String contentDisposition = response.headers().firstValue("Content-Disposition").orElse("");
            if (contentDisposition.contains("filename=")) {
                String[] parts = contentDisposition.split("filename=");
                if (parts.length > 1) {
                    fileName = parts[1].replace("\"", "");
                }
            }

            byte[] fileData = response.body();
            downloadFile(fileData, fileName, customPath);
        } else {
            String errorBody = new String(response.body());
            try {
                Map<String, String> error = objectMapper.readValue(errorBody, Map.class);
                throw new RuntimeException(error.getOrDefault("error", "Błąd eksportu gier"));
            } catch (Exception e) {
                throw new RuntimeException("Błąd eksportu gier. Status: " + response.statusCode());
            }
        }
    }

    private void downloadFile(byte[] fileData, String fileName, String customPath) {
        try {
            java.nio.file.Path targetPath;
            if (customPath != null && !customPath.trim().isEmpty()) {
                targetPath = java.nio.file.Paths.get(customPath, fileName);
            } else {
                targetPath = java.nio.file.Paths.get(System.getProperty("user.home"), "Downloads", fileName);
            }

            // Utwórz katalog jeśli nie istnieje
            java.nio.file.Files.createDirectories(targetPath.getParent());

            java.nio.file.Files.write(targetPath, fileData);
            System.out.println("Plik został zapisany w: " + targetPath);
        } catch (Exception e) {
            throw new RuntimeException("Błąd zapisywania pliku: " + e.getMessage());
        }
    }
}
