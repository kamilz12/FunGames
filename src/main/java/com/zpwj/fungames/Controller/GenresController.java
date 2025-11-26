package com.zpwj.fungames.Controller;

import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Services.GenresService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/genres")
@RequiredArgsConstructor
public class GenresController {

    private final GenresService genresService;

    @GetMapping("/for-games")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<Genres>> getAllGenresForGames() {
        List<Genres> genres = genresService.getAllGenres();
        return ResponseEntity.ok(genres);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Genres>> getAllGenres() {
        List<Genres> genres = genresService.getAllGenres();
        return ResponseEntity.ok(genres);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getGenreById(@PathVariable Long id) {
        return genresService.getGenreById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Gatunek o id " + id + " nie istnieje!");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
                });
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getGenreByName(@RequestParam String name) {
        return genresService.getGenreByName(name)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Gatunek o nazwie '" + name + "' nie istnieje!");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
                });
    }


    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createGenre(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        Genres genre = genresService.createGenre(name);
        return ResponseEntity.status(HttpStatus.CREATED).body(genre);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateGenre(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String name = request.get("name");
        Genres genre = genresService.updateGenre(id, name);
        return ResponseEntity.ok(genre);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteGenre(@PathVariable Long id) {
        genresService.deleteGenre(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Gatunek został usunięty pomyślnie!");
        return ResponseEntity.ok(response);
    }

    /**
     * Importuje gatunki z pliku JSON
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> importGenres(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Plik nie może być pusty!");
        }

        if (!"application/json".equals(file.getContentType()) && (file.getOriginalFilename() == null || !file.getOriginalFilename().endsWith(".json"))) {
            throw new IllegalArgumentException("Plik musi być w formacie JSON!");
        }

        String content;
        try {
            content = new String(file.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException ioe) {
            throw new IllegalArgumentException("Błąd podczas odczytu pliku: " + ioe.getMessage());
        }
        List<Genres> importedGenres = genresService.importGenresFromJson(content);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Pomyślnie zaimportowano " + importedGenres.size() + " gatunków!");
        response.put("importedCount", importedGenres.size());
        response.put("importedGenres", importedGenres);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
