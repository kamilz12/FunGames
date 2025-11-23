package com.zpwj.fungames.Controller;

import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Services.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    @GetMapping("/game/{gameId}")
    public ResponseEntity<List<Review>> getReviewsByGameId(@PathVariable Long gameId) {
        List<Review> reviews = reviewService.getReviewsByGameId(gameId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getReviewsByUserId(@PathVariable Long userId) {
        List<Review> reviews = reviewService.getReviewsByUserId(userId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/my")
    public ResponseEntity<List<Review>> getMyReviews(@AuthenticationPrincipal User user) {
        List<Review> reviews = reviewService.getReviewsByUserId(user.getId());
        return ResponseEntity.ok(reviews);
    }

    @PostMapping("/game/{gameId}")
    public ResponseEntity<?> createReviewForGame(
            @PathVariable Long gameId,
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal User user) {
        try {
            String name = (String) request.get("name");
            String content = (String) request.get("content");
            float rating;

            Object ratingObj = request.get("rating");
            if (ratingObj instanceof Integer) {
                rating = ((Integer) ratingObj).floatValue();
            } else if (ratingObj instanceof Double) {
                rating = ((Double) ratingObj).floatValue();
            } else {
                rating = Float.parseFloat(ratingObj.toString());
            }

            Review review = reviewService.createReviewForGame(name, content, rating, gameId, user.getId());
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
    public ResponseEntity<?> updateReview(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal User user) {
        try {
            String name = (String) request.get("name");
            String content = (String) request.get("content");
            float rating;

            Object ratingObj = request.get("rating");
            if (ratingObj instanceof Integer) {
                rating = ((Integer) ratingObj).floatValue();
            } else if (ratingObj instanceof Double) {
                rating = ((Double) ratingObj).floatValue();
            } else {
                rating = Float.parseFloat(ratingObj.toString());
            }

            Review review = reviewService.updateReview(id, name, content, rating, user.getId());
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
    public ResponseEntity<?> deleteReview(@PathVariable Long id, @AuthenticationPrincipal User user) {
        try {
            reviewService.deleteReview(id, user.getId());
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
