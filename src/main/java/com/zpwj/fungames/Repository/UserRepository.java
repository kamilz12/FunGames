package com.zpwj.fungames.Repository;


import com.zpwj.fungames.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Kluczowa metoda: Spring Data JPA automatycznie wygeneruje
    // zapytanie SQL (SELECT * FROM _user WHERE username = ?)
    Optional<User> findByUsername(String username);
}