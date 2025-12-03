package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Repository.GamesRepository;
import com.zpwj.fungames.Repository.ReviewRepository;
import com.zpwj.fungames.Repository.UserGameRepository;
import com.zpwj.fungames.Repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final GamesRepository gamesRepository;
    private final UserGameRepository userGameRepository;
    private final GamesService gamesService;

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    @Transactional

    public List<Review> getReviewsByGameId(Long gameId) {
        return reviewRepository.findByGameId(gameId);
    }

    @Transactional

    public List<Review> getReviewsByUserId(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    @Transactional

    public Review createReviewForGame(String name, String content, float rating, Long gameId, Long userId) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa recenzji nie może być pusta!");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Treść recenzji nie może być pusta!");
        }

        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 10!");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik o id " + userId + " nie istnieje!"));

        Games game = gamesRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Gra o id " + gameId + " nie istnieje!"));

        if (!userGameRepository.existsByUserIdAndGameId(userId, gameId)) {
            throw new IllegalArgumentException("Możesz recenzować tylko gry z Twojej biblioteki!");
        }

        if (reviewRepository.existsByUserIdAndGameId(userId, gameId)) {
            throw new IllegalArgumentException("Już dodałeś recenzję dla tej gry!");
        }
        Review review = Review.builder()
                .name(name.trim())
                .content(content.trim())
                .rating(rating)
                .user(user)
                .game(game)
                .build();

        Review savedReview = reviewRepository.save(review);

        gamesService.updateGameRating(gameId);

        return savedReview;
    }

    @Transactional
    public Review updateReview(Long id, String name, String content, float rating, Long userId) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recenzja o id " + id + " nie istnieje!"));

        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik nie istnieje!"));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> "ROLE_ADMIN".equals(role.getName()));
        boolean isOwner = review.getUser().getId().equals(userId);

        if (!isOwner && !isAdmin) {
            throw new IllegalArgumentException("Możesz edytować tylko swoje recenzje!");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa recenzji nie może być pusta!");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Treść recenzji nie może być pusta!");
        }

        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Ocena musi być w zakresie od 0 do 10!");
        }
        review.setName(name.trim());
        review.setContent(content.trim());
        review.setRating(rating);

        Review updatedReview = reviewRepository.save(review);


        return updatedReview;
    }

    @Transactional

    public void deleteReview(Long id, Long userId) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recenzja o id " + id + " nie istnieje!"));

        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik nie istnieje!"));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> "ROLE_ADMIN".equals(role.getName()));
        boolean isOwner = review.getUser().getId().equals(userId);

        System.out.println("DeleteReview - isAdmin: " + isAdmin);
        System.out.println("DeleteReview - isOwner: " + isOwner);

        if (!isOwner && !isAdmin) {
            throw new IllegalArgumentException("Możesz usunąć tylko swoje recenzje!");
        }

        Long gameId = review.getGame().getId();
        reviewRepository.delete(review);

        gamesService.updateGameRating(gameId);
    }
}
