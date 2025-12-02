package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.Model.Publisher;
import com.zpwj.fungames.Repository.GamesRepository;
import com.zpwj.fungames.Repository.GenresRepository;
import com.zpwj.fungames.Repository.PlatformsRepository;
import com.zpwj.fungames.Repository.PublisherRepository;
import com.zpwj.fungames.Repository.ReviewRepository;
import com.zpwj.fungames.Repository.UserGameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static com.zpwj.fungames.Services.GamesSpecifications.*;

/**
 * SOLID Principles Applied:
 * - SRP (Single Responsibility Principle): Ta klasa odpowiada TYLKO za logikę biznesową gier
 * - DIP (Dependency Inversion Principle): Zależności wstrzykiwane przez interfejsy (repositories)
 */
@Service
@RequiredArgsConstructor
public class GamesService {
    // DIP: Zależności od abstrakcji (interfejsów Repository), nie konkretnych implementacji
    private final GamesRepository gamesRepository;
    private final GenresRepository genresRepository;
    private final PlatformsRepository platformsRepository;
    private final PublisherRepository publisherRepository;
    private final ReviewRepository reviewRepository;
    private final UserGameRepository userGameRepository;

    @Transactional(readOnly = true)
    public Page<Games> search(String title, Long genreId, Long platformId, Integer minYear, Integer maxYear, Double minRating, Double maxRating, Pageable pageable) {
        if (minYear != null && maxYear != null && minYear > maxYear) {
            throw new IllegalArgumentException("Minimalny rok nie może być większy niż maksymalny");
        }
        if (minRating != null && maxRating != null && minRating > maxRating) {
            throw new IllegalArgumentException("Minimalna ocena nie może być większa niż maksymalna");
        }
        Specification<Games> spec = Specification.allOf(
                titleContains(title),
                genreIdEquals(genreId),
                platformIdEquals(platformId),
                releaseYearGte(minYear),
                releaseYearLte(maxYear),
                ratingGte(minRating),
                ratingLte(maxRating)
        );
        return gamesRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Games> get(Long id) {
        return gamesRepository.findById(id);
    }

    @Transactional
    public Games create(String title, String description, Integer releaseYear, Long genreId, Long platformId, Long publisherId) {
        Genres genre = genresRepository.findById(genreId).orElseThrow(() -> new IllegalArgumentException("Nie znaleziono gatunku: " + genreId));
        Platforms platform = platformsRepository.findById(platformId).orElseThrow(() -> new IllegalArgumentException("Nie znaleziono platformy: " + platformId));
        Publisher publisher = publisherId != null ?
                publisherRepository.findById(publisherId).orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydawcy: " + publisherId)) : null;

        Games g = Games.builder()
                .title(title)
                .description(description)
                .releaseYear(releaseYear)
                .genre(genre)
                .platform(platform)
                .publisher(publisher)
                .build();
        return gamesRepository.save(g);
    }

    @Transactional
    public Games update(Long id, String title, String description, Integer releaseYear, Long genreId, Long platformId, Long publisherId) {
        Games g = gamesRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Gra nie istnieje: " + id));
        if (title != null) g.setTitle(title);
        if (description != null) g.setDescription(description);
        if (releaseYear != null) g.setReleaseYear(releaseYear);
        if (genreId != null) {
            Genres genre = genresRepository.findById(genreId).orElseThrow(() -> new IllegalArgumentException("Nie znaleziono gatunku: " + genreId));
            g.setGenre(genre);
        }
        if (platformId != null) {
            Platforms platform = platformsRepository.findById(platformId).orElseThrow(() -> new IllegalArgumentException("Nie znaleziono platformy: " + platformId));
            g.setPlatform(platform);
        }
        if (publisherId != null) {
            Publisher publisher = publisherRepository.findById(publisherId).orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wydawcy: " + publisherId));
            g.setPublisher(publisher);
        }
        return gamesRepository.save(g);
    }

    @Transactional
    public void delete(Long id) {
        if (!gamesRepository.existsById(id)) {
            throw new IllegalArgumentException("Gra nie istnieje: " + id);
        }

        userGameRepository.deleteByGameId(id);
        gamesRepository.deleteById(id);
    }

    @Transactional
    public void updateGameRating(Long gameId) {
        Games game = gamesRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Gra nie istnieje: " + gameId));

        gamesRepository.save(game);
    }

    @Transactional(readOnly = true)
    public Double getAverageRating(Long gameId) {
        return reviewRepository.findAverageRatingByGameId(gameId).orElse(null);
    }

    @Transactional(readOnly = true)
    public Long getReviewsCount(Long gameId) {
        return reviewRepository.countByGameId(gameId);
    }

    @Transactional(readOnly = true)
    public List<Games> getAllForExport() {
        return gamesRepository.findAll();
    }
}
