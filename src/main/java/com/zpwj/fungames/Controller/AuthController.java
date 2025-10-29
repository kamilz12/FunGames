package com.zpwj.fungames.Controller;

import com.zpwj.fungames.Request.AuthRequest;
import com.zpwj.fungames.Request.RegisterRequest;
import com.zpwj.fungames.Response.AuthResponse;
import com.zpwj.fungames.Services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Niepoprawa nazwa użytkownika lub hasło");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas logowania: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            // Walidacja czy hasła się zgadzają
            if (!request.password().equals(request.confirmPassword())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Hasła nie są identyczne!");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            AuthRequest authRequest = new AuthRequest(request.username(), request.password());

            AuthResponse response = authService.register(authRequest);

            Map<String, Object> result = new HashMap<>();
            result.put("message", "Rejestracja przebiegła pomyślnie!");
            result.put("token", response.token());

            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Błąd podczas rejestracji: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
