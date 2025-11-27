package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Repository.GamesRepository;
import com.zpwj.fungames.Repository.ReviewRepository;
import com.zpwj.fungames.Repository.UserGameRepository;
import com.zpwj.fungames.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private GamesRepository gamesRepository;
    @Mock
    private UserGameRepository userGameRepository;
    @Mock
    private GamesService gamesService;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void createReview_success_returnsSavedReview() {
        User user = User.builder().id(1L).username("u").roles(Set.of()).build();
        Games game = Games.builder().id(2L).title("G").build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(gamesRepository.findById(2L)).thenReturn(Optional.of(game));
        when(userGameRepository.existsByUserIdAndGameId(1L, 2L)).thenReturn(true);
        when(reviewRepository.existsByUserIdAndGameId(1L, 2L)).thenReturn(false);
        when(reviewRepository.save(any(Review.class))).thenAnswer(i -> i.getArgument(0));

        Review r = reviewService.createReviewForGame("Name", "Content", 8.5f, 2L, 1L);

        assertNotNull(r);
        assertEquals("Name", r.getName());
        verify(gamesService, times(1)).updateGameRating(2L);
    }

    @Test
    void createReview_userNotInLibrary_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(User.builder().id(1L).build()));
        when(gamesRepository.findById(2L)).thenReturn(Optional.of(Games.builder().id(2L).build()));
        when(userGameRepository.existsByUserIdAndGameId(1L, 2L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReviewForGame("N", "C", 5f, 2L, 1L));
    }

    @Test
    void updateReview_notOwnerNotAdmin_throws() {
        User owner = User.builder().id(1L).username("owner").roles(Set.of()).build();
        User other = User.builder().id(2L).username("other").roles(Set.of()).build();
        Review review = Review.builder().id(10L).user(owner).game(Games.builder().id(2L).build()).build();

        when(reviewRepository.findById(10L)).thenReturn(Optional.of(review));
        when(userRepository.findById(2L)).thenReturn(Optional.of(other));

        assertThrows(IllegalArgumentException.class, () -> reviewService.updateReview(10L, "N", "C", 5f, 2L));
    }

    @Test
    void deleteReview_owner_deletesAndUpdates() {
        User owner = User.builder().id(1L).username("owner").roles(Set.of()).build();
        Games game = Games.builder().id(2L).build();
        Review review = Review.builder().id(10L).user(owner).game(game).build();

        when(reviewRepository.findById(10L)).thenReturn(Optional.of(review));
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));

        doNothing().when(reviewRepository).delete(review);
        doNothing().when(gamesService).updateGameRating(2L);

        reviewService.deleteReview(10L, 1L);

        verify(reviewRepository, times(1)).delete(review);
        verify(gamesService, times(1)).updateGameRating(2L);
    }
}

