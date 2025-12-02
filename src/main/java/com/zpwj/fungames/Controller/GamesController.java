package com.zpwj.fungames.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Services.GamesService;
import com.zpwj.fungames.Services.UserGameService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SOLID Principles Applied:
 * - SRP (Single Responsibility Principle): Kontroler odpowiada TYLKO za obsługę HTTP requests dla gier
 * - DIP (Dependency Inversion Principle): Zależności od serwisów wstrzykiwane przez konstruktor
 */
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GamesController {

    // DIP: Zależności od abstrakcji serwisów
    private final GamesService gamesService;
    private final UserGameService userGameService;

    @GetMapping
    public ResponseEntity<?> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false) Long platformId,
            @RequestParam(required = false) Integer minYear,
            @RequestParam(required = false) Integer maxYear,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Double maxRating,
            Pageable pageable
    ) {
        Page<Games> page = gamesService.search(title, genreId, platformId, minYear, maxYear, minRating, maxRating, pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return gamesService.get(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Gra o id " + id + " nie istnieje!");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
                });
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> req) {
        String title = (String) req.get("title");
        String description = (String) req.get("description");
        Integer releaseYear = req.get("releaseYear") == null ? null : ((Number) req.get("releaseYear")).intValue();
        Long genreId = req.get("genreId") == null ? null : ((Number) req.get("genreId")).longValue();
        Long platformId = req.get("platformId") == null ? null : ((Number) req.get("platformId")).longValue();
        Long publisherId = req.get("publisherId") == null ? null : ((Number) req.get("publisherId")).longValue();
        Games created = gamesService.create(title, description, releaseYear, genreId, platformId, publisherId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> req) {
        String title = (String) req.get("title");
        String description = (String) req.get("description");
        Integer releaseYear = req.get("releaseYear") == null ? null : ((Number) req.get("releaseYear")).intValue();
        Long genreId = req.get("genreId") == null ? null : ((Number) req.get("genreId")).longValue();
        Long platformId = req.get("platformId") == null ? null : ((Number) req.get("platformId")).longValue();
        Long publisherId = req.get("publisherId") == null ? null : ((Number) req.get("publisherId")).longValue();
        Games updated = gamesService.update(id, title, description, releaseYear, genreId, platformId, publisherId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        gamesService.delete(id);
        Map<String, String> ok = new HashMap<>();
        ok.put("message", "Gra została usunięta pomyślnie!");
        return ResponseEntity.ok(ok);
    }


    @GetMapping("/my-games")
    public ResponseEntity<?> getMyGames(@AuthenticationPrincipal User user) {
        List<Games> games = userGameService.getUserGames(user.getId());
        return ResponseEntity.ok(games);
    }


    @PostMapping("/{gameId}/add-to-library")
    public ResponseEntity<?> addGameToLibrary(@PathVariable Long gameId, @AuthenticationPrincipal User user) {
        userGameService.addGameToUser(user, gameId);
        Map<String, String> ok = new HashMap<>();
        ok.put("message", "Gra została dodana do Twojej biblioteki!");
        return ResponseEntity.status(HttpStatus.CREATED).body(ok);
    }

    @DeleteMapping("/{gameId}/remove-from-library")
    public ResponseEntity<?> removeGameFromLibrary(@PathVariable Long gameId, @AuthenticationPrincipal User user) {
        userGameService.removeGameFromUser(user.getId(), gameId);
        Map<String, String> ok = new HashMap<>();
        ok.put("message", "Gra została usunięta z Twojej biblioteki!");
        return ResponseEntity.ok(ok);
    }

    /**
     * Sprawdza czy użytkownik ma daną grę w bibliotece
     */
    @GetMapping("/{gameId}/in-library")
    public ResponseEntity<?> checkIfInLibrary(@PathVariable Long gameId, @AuthenticationPrincipal User user) {
        boolean hasGame = userGameService.hasGame(user.getId(), gameId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("inLibrary", hasGame);
        return ResponseEntity.ok(response);
    }

    /**
     * Zwraca średnią ocenę gry obliczoną z recenzji
     */
    @GetMapping("/{id}/rate")
    public ResponseEntity<?> getGameRating(@PathVariable Long id) {
        if (gamesService.get(id).isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Gra o id " + id + " nie istnieje!");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        Double averageRating = gamesService.getAverageRating(id);
        Long reviewsCount = gamesService.getReviewsCount(id);

        Map<String, Object> response = new HashMap<>();
        response.put("gameId", id);
        response.put("averageRating", averageRating);
        response.put("reviewsCount", reviewsCount);
        response.put("hasRating", averageRating != null);

        return ResponseEntity.ok(response);
    }

    /**
     * Eksportuje wszystkie gry do formatu JSON
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportGames(@AuthenticationPrincipal User user) {
        try {
            // Sprawdź czy użytkownik jest administratorem
            if (user == null || user.getRoles().stream().noneMatch(role -> "ROLE_ADMIN".equals(role.getName()))) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Dostęp zabroniony. Tylko administratorzy mogą eksportować gry.");

                ObjectMapper objectMapper = new ObjectMapper();
                String errorJson = objectMapper.writeValueAsString(error);
                byte[] errorBytes = errorJson.getBytes(StandardCharsets.UTF_8);

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .body(errorBytes);
            }

            List<Games> games = gamesService.getAllForExport();

            // Konwertuj do JSON
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonData = objectMapper.writeValueAsString(games);
            byte[] jsonBytes = jsonData.getBytes(StandardCharsets.UTF_8);

            // Ustaw odpowiednie nagłówki dla pobierania pliku
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"games_export.json\"");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/json");
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(jsonBytes.length));

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(jsonBytes);
        } catch (Exception e) {
            // W przypadku błędu zwróć błąd jako JSON
            try {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Błąd podczas eksportu gier: " + e.getMessage());

                ObjectMapper objectMapper = new ObjectMapper();
                String errorJson = objectMapper.writeValueAsString(error);
                byte[] errorBytes = errorJson.getBytes(StandardCharsets.UTF_8);

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .body(errorBytes);
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Błąd eksportu".getBytes());
            }
        }
    }
}
