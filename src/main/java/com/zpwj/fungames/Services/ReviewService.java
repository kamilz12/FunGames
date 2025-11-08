package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Repository.ReviewRepository;
import com.zpwj.fungames.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public Optional<Review> getReviewById(Long id) {
        return reviewRepository.findById(id);
    }

    public List<Review> getReviewsByMinRating(float minRating) {
        return reviewRepository.findByRatingGreaterThanEqual(minRating);
    }

    public List<Review> getReviewsByMaxRating(float maxRating) {
        return reviewRepository.findByRatingLessThanEqual(maxRating);
    }

    public List<Review> getReviewsByUserId(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    public List<Review> getReviewsByUsername(String username) {
        return reviewRepository.findByUserUsername(username);
    }

    public Review createReview(String name, float rating, Long userId) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa recenzji nie może być pusta!");
        }

        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 10!");
        }

        if (userId == null) {
            throw new IllegalArgumentException("ID użytkownika nie może być puste!");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik o id " + userId + " nie istnieje!"));

        Review review = Review.builder()
                .name(name.trim())
                .rating(rating)
                .user(user)
                .build();

        return reviewRepository.save(review);
    }

    public Review updateReview(Long id, String name, float rating, Long userId) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recenzja o id " + id + " nie istnieje!"));

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa recenzji nie może być pusta!");
        }

        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 10!");
        }

        review.setName(name.trim());
        review.setRating(rating);

        // Jeśli podano userId, zaktualizuj użytkownika
        if (userId != null) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Użytkownik o id " + userId + " nie istnieje!"));
            review.setUser(user);
        }

        return reviewRepository.save(review);
    }

    public void deleteReview(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new IllegalArgumentException("Recenzja o id " + id + " nie istnieje!");
        }
        reviewRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return reviewRepository.existsById(id);
    }
}


