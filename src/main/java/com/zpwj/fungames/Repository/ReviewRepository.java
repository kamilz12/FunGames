package com.zpwj.fungames.Repository;

import com.zpwj.fungames.Model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByGameId(Long gameId);

    List<Review> findByUserId(Long userId);

    List<Review> findByUserUsername(String username);

    boolean existsByUserIdAndGameId(Long userId, Long gameId);

    List<Review> findByRatingGreaterThanEqual(float rating);

    List<Review> findByRatingLessThanEqual(float rating);
}




