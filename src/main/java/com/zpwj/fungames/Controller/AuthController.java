package com.zpwj.fungames.Controller;

import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Request.AuthRequest;
import com.zpwj.fungames.Request.RegisterRequest;
import com.zpwj.fungames.Response.AuthResponse;
import com.zpwj.fungames.Services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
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

    // ============= ADMIN ENDPOINTS =============
    @PostMapping("/create-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createAdmin(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");

            if (username == null || username.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Nazwa użytkownika nie może być pusta"));
            }
            if (password == null || password.length() < 6) {
                return ResponseEntity.badRequest().body(Map.of("error", "Hasło musi mieć co najmniej 6 znaków"));
            }

            User admin = authService.createAdmin(username, password);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Administrator utworzony pomyślnie");
            response.put("user", authService.mapToUserResponse(admin));

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd podczas tworzenia administratora: " + e.getMessage()));
        }
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<User> users = authService.getAllUsers();
            return ResponseEntity.ok(authService.mapToUserResponseList(users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd podczas pobierania użytkowników: " + e.getMessage()));
        }
    }


    @PostMapping("/users/{userId}/add-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addRoleToUser(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        try {
            String roleName = request.get("roleName");
            if (roleName == null || roleName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Nazwa roli nie może być pusta"));
            }
            User user = authService.addRoleToUser(userId, roleName);
            return ResponseEntity.ok(Map.of(
                    "message", "Rola została dodana do użytkownika",
                    "user", authService.mapToUserResponse(user)
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd podczas dodawania roli: " + e.getMessage()));
        }
    }

    @DeleteMapping("/users/{userId}/remove-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeRoleFromUser(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        try {
            String roleName = request.get("roleName");
            if (roleName == null || roleName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Nazwa roli nie może być pusta"));
            }

            User user = authService.removeRoleFromUser(userId, roleName);
            return ResponseEntity.ok(Map.of(
                    "message", "Rola została usunięta z użytkownika",
                    "user", authService.mapToUserResponse(user)
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd podczas usuwania roli: " + e.getMessage()));
        }
    }

    @PutMapping("/users/{userId}/promote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> promoteToAdmin(@PathVariable Long userId) {
        try {
            User user = authService.promoteToAdmin(userId);
            return ResponseEntity.ok(Map.of(
                    "message", "Użytkownik został promowany do administratora",
                    "user", authService.mapToUserResponse(user)
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd podczas promowania użytkownika: " + e.getMessage()));
        }
    }

    @PutMapping("/users/{userId}/demote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> demoteToUser(@PathVariable Long userId) {
        try {
            User user = authService.demoteToUser(userId);
            return ResponseEntity.ok(Map.of(
                    "message", "Administrator został zdegradowany do użytkownika",
                    "user", authService.mapToUserResponse(user)
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd podczas degradowania użytkownika: " + e.getMessage()));
        }
    }

    @DeleteMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        try {
            authService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("message", "Użytkownik został usunięty"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Błąd podczas usuwania użytkownika: " + e.getMessage()));
        }
    }
}

