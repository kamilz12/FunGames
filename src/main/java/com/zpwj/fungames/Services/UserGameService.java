package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Model.UserGame;
import com.zpwj.fungames.Repository.GamesRepository;
import com.zpwj.fungames.Repository.UserGameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserGameService {

    private final UserGameRepository userGameRepository;
    private final GamesRepository gamesRepository;

    /**
     * Pobiera wszystkie gry użytkownika
     */
    @Transactional(readOnly = true)
    public List<Games> getUserGames(Long userId) {
        List<UserGame> userGames = userGameRepository.findByUserId(userId);
        return userGames.stream()
                .map(UserGame::getGame)
                .collect(Collectors.toList());
    }

    /**
     * Dodaje grę do biblioteki użytkownika
     */
    @Transactional
    public UserGame addGameToUser(User user, Long gameId) {
        // Sprawdź czy gra istnieje
        Games game = gamesRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Gra o id " + gameId + " nie istnieje"));

        // Sprawdź czy użytkownik już ma tę grę
        if (userGameRepository.existsByUserIdAndGameId(user.getId(), gameId)) {
            throw new IllegalArgumentException("Gra już znajduje się w Twojej bibliotece");
        }

        // Dodaj grę do biblioteki użytkownika
        UserGame userGame = UserGame.builder()
                .user(user)
                .game(game)
                .build();

        return userGameRepository.save(userGame);
    }

    /**
     * Usuwa grę z biblioteki użytkownika
     */
    @Transactional
    public void removeGameFromUser(Long userId, Long gameId) {
        UserGame userGame = userGameRepository.findByUserIdAndGameId(userId, gameId)
                .orElseThrow(() -> new IllegalArgumentException("Gra nie znajduje się w Twojej bibliotece"));

        userGameRepository.delete(userGame);
    }

    /**
     * Sprawdza czy użytkownik ma daną grę w bibliotece
     */
    @Transactional(readOnly = true)
    public boolean hasGame(Long userId, Long gameId) {
        return userGameRepository.existsByUserIdAndGameId(userId, gameId);
    }
}

