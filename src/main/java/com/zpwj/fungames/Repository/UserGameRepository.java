package com.zpwj.fungames.Repository;

import com.zpwj.fungames.Model.UserGame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserGameRepository extends JpaRepository<UserGame, Long> {

    /**
     * Znajduje wszystkie gry użytkownika
     */
    List<UserGame> findByUserId(Long userId);

    /**
     * Sprawdza czy użytkownik ma już daną grę w swojej bibliotece
     */
    Optional<UserGame> findByUserIdAndGameId(Long userId, Long gameId);

    /**
     * Sprawdza czy użytkownik ma daną grę w bibliotece
     */
    boolean existsByUserIdAndGameId(Long userId, Long gameId);
}

