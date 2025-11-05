package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.Repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;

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

    public Review createReview(String name, float rating) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa recenzji nie może być pusta!");
        }

        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 10!");
        }

        Review review = Review.builder()
                .name(name.trim())
                .rating(rating)
                .build();

        return reviewRepository.save(review);
    }

    public Review updateReview(Long id, String name, float rating) {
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


