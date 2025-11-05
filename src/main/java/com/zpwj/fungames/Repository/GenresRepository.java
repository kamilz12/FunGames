package com.zpwj.fungames.Repository;

import com.zpwj.fungames.Model.Genres;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GenresRepository extends JpaRepository<Genres, Long> {

    Optional<Genres> findByName(String name);

    boolean existsByName(String name);
}

