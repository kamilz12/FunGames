package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Games;
import org.springframework.data.jpa.domain.Specification;

/**
 * SOLID Principles Applied:
 * - OCP (Open/Closed Principle): Klasa otwarta na rozszerzenia (nowe specyfikacje)
 *   bez modyfikacji istniejącego kodu. Każde nowe kryterium wyszukiwania = nowa metoda.
 * - SRP (Single Responsibility Principle): Odpowiada TYLKO za tworzenie specyfikacji zapytań dla Games
 */
public class GamesSpecifications {
    // OCP: Możemy dodawać nowe metody specyfikacji bez zmiany istniejących
    public static Specification<Games> titleContains(String q) {
        return (root, query, cb) -> q == null || q.isBlank() ? null : cb.like(cb.lower(root.get("title")), "%" + q.toLowerCase() + "%");
    }

    public static Specification<Games> genreIdEquals(Long genreId) {
        return (root, query, cb) -> genreId == null ? null : cb.equal(root.get("genre").get("id"), genreId);
    }

    public static Specification<Games> platformIdEquals(Long platformId) {
        return (root, query, cb) -> platformId == null ? null : cb.equal(root.get("platform").get("id"), platformId);
    }

    public static Specification<Games> releaseYearGte(Integer minYear) {
        return (root, query, cb) -> minYear == null ? null : cb.greaterThanOrEqualTo(root.get("releaseYear"), minYear);
    }

    public static Specification<Games> releaseYearLte(Integer maxYear) {
        return (root, query, cb) -> maxYear == null ? null : cb.lessThanOrEqualTo(root.get("releaseYear"), maxYear);
    }

    public static Specification<Games> ratingGte(Double minRating) {
        return (root, query, cb) -> minRating == null ? null : cb.greaterThanOrEqualTo(root.get("rating"), minRating);
    }

    public static Specification<Games> ratingLte(Double maxRating) {
        return (root, query, cb) -> maxRating == null ? null : cb.lessThanOrEqualTo(root.get("rating"), maxRating);
    }
}

