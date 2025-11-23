package com.zpwj.fungames.Repository;

import com.zpwj.fungames.Model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByGameId(Long gameId);

    List<Review> findByUserId(Long userId);

    boolean existsByUserIdAndGameId(Long userId, Long gameId);


    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.game.id = :gameId")
    Optional<Double> findAverageRatingByGameId(@Param("gameId") Long gameId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.game.id = :gameId")
    Long countByGameId(@Param("gameId") Long gameId);
}




