package com.zpwj.fungames.Controller;

import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Services.GamesService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GamesController {

    private final GamesService gamesService;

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
        try {
            Page<Games> page = gamesService.search(title, genreId, platformId, minYear, maxYear, minRating, maxRating, pageable);
            return ResponseEntity.ok(page);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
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
    public ResponseEntity<?> create(@RequestBody Map<String, Object> req) {
        try {
            String title = (String) req.get("title");
            String description = (String) req.get("description");
            Integer releaseYear = req.get("releaseYear") == null ? null : ((Number) req.get("releaseYear")).intValue();
            Double rating = req.get("rating") == null ? null : ((Number) req.get("rating")).doubleValue();
            Long genreId = req.get("genreId") == null ? null : ((Number) req.get("genreId")).longValue();
            Long platformId = req.get("platformId") == null ? null : ((Number) req.get("platformId")).longValue();
            Games created = gamesService.create(title, description, releaseYear, rating, genreId, platformId);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> req) {
        try {
            String title = (String) req.get("title");
            String description = (String) req.get("description");
            Integer releaseYear = req.get("releaseYear") == null ? null : ((Number) req.get("releaseYear")).intValue();
            Double rating = req.get("rating") == null ? null : ((Number) req.get("rating")).doubleValue();
            Long genreId = req.get("genreId") == null ? null : ((Number) req.get("genreId")).longValue();
            Long platformId = req.get("platformId") == null ? null : ((Number) req.get("platformId")).longValue();
            Games updated = gamesService.update(id, title, description, releaseYear, rating, genreId, platformId);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            gamesService.delete(id);
            Map<String, String> ok = new HashMap<>();
            ok.put("message", "Gra została usunięta pomyślnie!");
            return ResponseEntity.ok(ok);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
}

