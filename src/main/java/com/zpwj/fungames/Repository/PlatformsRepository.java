package com.zpwj.fungames.Repository;

import com.zpwj.fungames.Model.Platforms;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlatformsRepository extends JpaRepository<Platforms, Long> {

    Optional<Platforms> findByName(String name);

    boolean existsByName(String name);
}