package com.zpwj.fungames.Services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Repository.GenresRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GenresService {

    private final GenresRepository genresRepository;

    public List<Genres> getAllGenres() {
        return genresRepository.findAll();
    }

    public Optional<Genres> getGenreById(Long id) {
        return genresRepository.findById(id);
    }

    public Optional<Genres> getGenreByName(String name) {
        return genresRepository.findByName(name);
    }

    public Genres createGenre(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa gatunku nie może być pusta!");
        }

        if (genresRepository.existsByName(name.trim())) {
            throw new IllegalArgumentException("Gatunek o nazwie '" + name.trim() + "' już istnieje!");
        }

        Genres genre = Genres.builder()
                .name(name.trim())
                .build();

        return genresRepository.save(genre);
    }

    public Genres updateGenre(Long id, String name) {
        Genres genre = genresRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Gatunek o id " + id + " nie istnieje!"));

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa gatunku nie może być pusta!");
        }

        genresRepository.findByName(name.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("Gatunek o nazwie '" + name.trim() + "' już istnieje!");
            }
        });

        genre.setName(name.trim());
        return genresRepository.save(genre);
    }

    @Transactional
    public void deleteGenre(Long id) {
        if (!genresRepository.existsById(id)) {
            throw new IllegalArgumentException("Gatunek o id " + id + " nie istnieje!");
        }
        genresRepository.deleteById(id);
    }

    @Transactional
    public List<Genres> importGenres(List<Map<String, Object>> genresData) {
        List<Genres> importedGenres = new ArrayList<>();
        int skippedCount = 0;

        for (Map<String, Object> genreMap : genresData) {
            try {
                String name = (String) genreMap.get("name");

                if (name == null || name.trim().isEmpty()) {
                    skippedCount++;
                    continue;
                }

                Optional<Genres> existingGenre = getGenreByName(name.trim());
                if (existingGenre.isPresent()) {
                    skippedCount++;
                    continue;
                }

                Genres newGenre = Genres.builder()
                        .name(name.trim())
                        .build();

                Genres savedGenre = genresRepository.save(newGenre);
                importedGenres.add(savedGenre);

            } catch (Exception e) {
                System.err.println("Błąd podczas importu gatunku: " + e.getMessage());
                skippedCount++;
            }
        }

        if (skippedCount > 0) {
            System.out.println("Pominięto " + skippedCount + " gatunków (duplikaty lub błędne dane)");
        }

        return importedGenres;
    }

    @Transactional
    public List<Genres> importGenresFromJson(String jsonContent) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            List<Map<String, Object>> genresData = objectMapper.readValue(jsonContent,
                    new TypeReference<List<Map<String, Object>>>() {
                    });

            return importGenres(genresData);
        } catch (Exception e) {
            throw new IllegalArgumentException("Błąd parsowania JSON: " + e.getMessage(), e);
        }
    }
}
