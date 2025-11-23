package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Repository.GamesRepository;
import com.zpwj.fungames.Repository.ReviewRepository;
import com.zpwj.fungames.Repository.UserRepository;
import com.zpwj.fungames.Repository.UserGameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final GamesRepository gamesRepository;
    private final UserGameRepository userGameRepository;

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public List<Review> getReviewsByGameId(Long gameId) {
        return reviewRepository.findByGameId(gameId);
    }

    public List<Review> getReviewsByUserId(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    public Review createReviewForGame(String name, String content, float rating, Long gameId, Long userId) {
        // Walidacja danych wejściowych
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa recenzji nie może być pusta!");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Treść recenzji nie może być pusta!");
        }

        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 10!");
        }

        // Sprawdź czy użytkownik istnieje
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik o id " + userId + " nie istnieje!"));

        // Sprawdź czy gra istnieje
        Games game = gamesRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Gra o id " + gameId + " nie istnieje!"));

        // Sprawdź czy użytkownik ma grę w bibliotece
        if (!userGameRepository.existsByUserIdAndGameId(userId, gameId)) {
            throw new IllegalArgumentException("Możesz recenzować tylko gry z Twojej biblioteki!");
        }

        // Sprawdź czy użytkownik już nie dodał recenzji dla tej gry
        if (reviewRepository.existsByUserIdAndGameId(userId, gameId)) {
            throw new IllegalArgumentException("Już dodałeś recenzję dla tej gry!");
        }

        // Stwórz recenzję
        Review review = Review.builder()
                .name(name.trim())
                .content(content.trim())
                .rating(rating)
                .user(user)
                .game(game)
                .build();

        return reviewRepository.save(review);
    }

    public Review updateReview(Long id, String name, String content, float rating, Long userId) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recenzja o id " + id + " nie istnieje!"));

        // Sprawdź czy użytkownik jest właścicielem recenzji
        if (!review.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Możesz edytować tylko swoje recenzje!");
        }

        // Walidacja danych
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa recenzji nie może być pusta!");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Treść recenzji nie może być pusta!");
        }

        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 10!");
        }

        // Aktualizuj dane
        review.setName(name.trim());
        review.setContent(content.trim());
        review.setRating(rating);

        return reviewRepository.save(review);
    }

    public void deleteReview(Long id, Long userId) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recenzja o id " + id + " nie istnieje!"));

        // Sprawdź czy użytkownik jest właścicielem recenzji
        if (!review.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Możesz usunąć tylko swoje recenzje!");
        }

        reviewRepository.delete(review);
    }
}
