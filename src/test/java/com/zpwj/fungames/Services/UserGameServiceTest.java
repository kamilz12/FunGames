package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Model.UserGame;
import com.zpwj.fungames.Repository.GamesRepository;
import com.zpwj.fungames.Repository.UserGameRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserGameServiceTest {

    @Mock
    private UserGameRepository userGameRepository;

    @Mock
    private GamesRepository gamesRepository;

    @InjectMocks
    private UserGameService userGameService;

    @Test
    void getUserGames_returnsGamesList() {
        User user = User.builder().id(1L).username("u").build();
        Games g = Games.builder().id(2L).title("G").build();
        UserGame ug = UserGame.builder().id(5L).user(user).game(g).build();

        when(userGameRepository.findByUserId(1L)).thenReturn(List.of(ug));

        List<Games> res = userGameService.getUserGames(1L);
        assertEquals(1, res.size());
        assertEquals(2L, res.get(0).getId());
    }

    @Test
    void addGameToUser_gameMissing_throws() {
        User user = User.builder().id(1L).build();
        when(gamesRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userGameService.addGameToUser(user, 10L));
    }

    @Test
    void addGameToUser_duplicate_throws() {
        User user = User.builder().id(1L).build();
        Games g = Games.builder().id(2L).build();
        when(gamesRepository.findById(2L)).thenReturn(Optional.of(g));
        when(userGameRepository.existsByUserIdAndGameId(1L, 2L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userGameService.addGameToUser(user, 2L));
    }

    @Test
    void hasGame_checksRepository() {
        when(userGameRepository.existsByUserIdAndGameId(1L, 2L)).thenReturn(true);
        assertTrue(userGameService.hasGame(1L, 2L));
    }
}

