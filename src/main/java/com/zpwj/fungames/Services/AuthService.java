package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Repository.UserRepository;
import com.zpwj.fungames.Request.AuthRequest;
import com.zpwj.fungames.Response.AuthResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(AuthRequest request) throws AuthenticationException {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());

        final String jwt = jwtService.generateToken(userDetails);

        return new AuthResponse(jwt);
    }

    public AuthResponse register(AuthRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException("Użytkownik o nazwie: " + request.username() + " już istnieje!");
        }

        if (request.username() == null || request.username().trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa użytkownika nie może być pusta!");
        }
        if (request.password() == null || request.password().length() < 6) {
            throw new IllegalArgumentException("Hasło musi mieć co najmniej 6 znaków!");
        }

        User newUser = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role("USER")
                .build();

        userRepository.save(newUser);

        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());

        final String jwt = jwtService.generateToken(userDetails);

        return new AuthResponse(jwt);
    }
}


