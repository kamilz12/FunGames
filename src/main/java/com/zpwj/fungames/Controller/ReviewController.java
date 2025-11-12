package com.zpwj.fungames.Controller;

import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.Services.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        List<Review> reviews = reviewService.getAllReviews();
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getReviewById(@PathVariable Long id) {
        return reviewService.getReviewById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Recenzja o id " + id + " nie istnieje!");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
                });
    }

    @GetMapping("/rating/min")
    public ResponseEntity<List<Review>> getReviewsByMinRating(@RequestParam float rating) {
        List<Review> reviews = reviewService.getReviewsByMinRating(rating);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/rating/max")
    public ResponseEntity<List<Review>> getReviewsByMaxRating(@RequestParam float rating) {
        List<Review> reviews = reviewService.getReviewsByMaxRating(rating);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getReviewsByUserId(@PathVariable Long userId) {
        List<Review> reviews = reviewService.getReviewsByUserId(userId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/user/username/{username}")
    public ResponseEntity<List<Review>> getReviewsByUsername(@PathVariable String username) {
        List<Review> reviews = reviewService.getReviewsByUsername(username);
        return ResponseEntity.ok(reviews);
    }

    @PostMapping
    public ResponseEntity<?> createReview(@RequestBody Map<String, Object> request) {
        try {
            String name = (String) request.get("name");
            float rating;

            // Obsługa różnych typów dla rating (może przyjść jako Integer lub Double)
            Object ratingObj = request.get("rating");
            if (ratingObj instanceof Integer) {
                rating = ((Integer) ratingObj).floatValue();
            } else if (ratingObj instanceof Double) {
                rating = ((Double) ratingObj).floatValue();
            } else {
                rating = Float.parseFloat(ratingObj.toString());
            }

            Review review = reviewService.createReview(name, rating);
            // Pobierz userId z żądania
            Long userId = null;
            Object userIdObj = request.get("userId");
            if (userIdObj instanceof Integer) {
                userId = ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Long) {
                userId = (Long) userIdObj;
            } else if (userIdObj != null) {
                userId = Long.parseLong(userIdObj.toString());
            }

            Review review = reviewService.createReview(name, rating, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(review);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas tworzenia recenzji: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateReview(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            String name = (String) request.get("name");
            float rating;

            // Obsługa różnych typów dla rating
            Object ratingObj = request.get("rating");
            if (ratingObj instanceof Integer) {
                rating = ((Integer) ratingObj).floatValue();
            } else if (ratingObj instanceof Double) {
                rating = ((Double) ratingObj).floatValue();
            } else {
                rating = Float.parseFloat(ratingObj.toString());
            }

            Review review = reviewService.updateReview(id, name, rating);
            // Pobierz userId z żądania (opcjonalne przy aktualizacji)
            Long userId = null;
            Object userIdObj = request.get("userId");
            if (userIdObj instanceof Integer) {
                userId = ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Long) {
                userId = (Long) userIdObj;
            } else if (userIdObj != null) {
                userId = Long.parseLong(userIdObj.toString());
            }

            Review review = reviewService.updateReview(id, name, rating, userId);
            return ResponseEntity.ok(review);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas aktualizacji recenzji: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReview(@PathVariable Long id) {
        try {
            reviewService.deleteReview(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Recenzja została usunięta pomyślnie!");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas usuwania recenzji: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

