package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Repository.GenresRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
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

        // Sprawdź czy nowa nazwa już nie istnieje (z wyłączeniem tego samego gatunku)
        genresRepository.findByName(name.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("Gatunek o nazwie '" + name.trim() + "' już istnieje!");
            }
        });

        genre.setName(name.trim());
        return genresRepository.save(genre);
    }

    public void deleteGenre(Long id) {
        if (!genresRepository.existsById(id)) {
            throw new IllegalArgumentException("Gatunek o id " + id + " nie istnieje!");
        }
        genresRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return genresRepository.existsById(id);
    }

    public boolean existsByName(String name) {
        return genresRepository.existsByName(name);
    }
}

