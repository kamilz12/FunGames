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
        try {
            String name = request.get("name");
            Genres genre = genresService.createGenre(name);
            return ResponseEntity.status(HttpStatus.CREATED).body(genre);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas tworzenia gatunku: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateGenre(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String name = request.get("name");
            Genres genre = genresService.updateGenre(id, name);
            return ResponseEntity.ok(genre);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas aktualizacji gatunku: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteGenre(@PathVariable Long id) {
        try {
            genresService.deleteGenre(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Gatunek został usunięty pomyślnie!");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas usuwania gatunku: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Importuje gatunki z pliku JSON
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> importGenres(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            if (file.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Plik nie może być pusty!");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            if (!"application/json".equals(file.getContentType()) && !file.getOriginalFilename().endsWith(".json")) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Plik musi być w formacie JSON!");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            String content = new String(file.getBytes(), "UTF-8");
            List<Genres> importedGenres = genresService.importGenresFromJson(content);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Pomyślnie zaimportowano " + importedGenres.size() + " gatunków!");
            response.put("importedCount", importedGenres.size());
            response.put("importedGenres", importedGenres);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas importu gatunków: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}
