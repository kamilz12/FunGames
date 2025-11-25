package com.zpwj.fungames.Services;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

    @Test
    void generateAndValidateToken_success() {
        UserDetails user = User.withUsername("alice").password("pwd").roles("USER").build();
        String token = jwtService.generateToken(user);
        assertNotNull(token);

        String username = jwtService.extractUsername(token);
        assertEquals("alice", username);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void tokenValidation_failsForDifferentUser() {
        UserDetails user = User.withUsername("bob").password("pwd").roles("USER").build();
        String token = jwtService.generateToken(user);
        assertFalse(jwtService.isTokenValid(token, User.withUsername("other").password("pwd").roles("USER").build()));
    }
}

