package com.zpwj.fungames.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.frontend.security.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Service
public class ReviewRestService {
    private static final TypeReference<List<Review>> REVIEW_LIST_TYPE = new TypeReference<List<Review>>() {
    };

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String baseUrl = "http://localhost:8080/api/reviews";

    public List<Review> getAll() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), REVIEW_LIST_TYPE);
        }
        throw new RuntimeException("Błąd pobierania recenzji");
    }

    public List<Review> getMyReviews() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/my"))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), REVIEW_LIST_TYPE);
        }
        throw new RuntimeException("Błąd pobierania moich recenzji");
    }

    public List<Review> getReviewsForGame(Long gameId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/game/" + gameId))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), REVIEW_LIST_TYPE);
        }
        throw new RuntimeException("Błąd pobierania recenzji dla gry");
    }

    public Review createReviewForGame(Long gameId, String name, String content, float rating) throws Exception {
        Map<String, Object> body = Map.of(
                "name", name,
                "content", content,
                "rating", rating
        );
        String jsonBody = objectMapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/game/" + gameId))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            return objectMapper.readValue(response.body(), Review.class);
        }

        String errorBody = response.body();
        if (errorBody.contains("error")) {
            Map<String, String> errorMap = objectMapper.readValue(errorBody, Map.class);
            throw new RuntimeException(errorMap.get("error"));
        }

        throw new RuntimeException("Błąd tworzenia recenzji");
    }

    public Review update(Long id, String name, String content, float rating) throws Exception {
        Map<String, Object> body = Map.of(
                "name", name,
                "content", content,
                "rating", rating
        );
        String jsonBody = objectMapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + id))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), Review.class);
        }

        String errorBody = response.body();
        if (errorBody.contains("error")) {
            Map<String, String> errorMap = objectMapper.readValue(errorBody, Map.class);
            throw new RuntimeException(errorMap.get("error"));
        }

        throw new RuntimeException("Błąd aktualizacji recenzji");
    }

    public void delete(Long id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/" + id))
                .header("Authorization", "Bearer " + SecurityContextHolder.getToken())
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            String errorBody = response.body();
            if (errorBody.contains("error")) {
                Map<String, String> errorMap = objectMapper.readValue(errorBody, Map.class);
                throw new RuntimeException(errorMap.get("error"));
            }
            throw new RuntimeException("Błąd usuwania recenzji");
        }
    }
}
