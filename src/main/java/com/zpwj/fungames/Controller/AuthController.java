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
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Hasła nie są identyczne!");
        }

        AuthRequest authRequest = new AuthRequest(request.username(), request.password());

        AuthResponse response = authService.register(authRequest);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Rejestracja przebiegła pomyślnie!");
        result.put("token", response.token());

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // ============= ADMIN ENDPOINTS =============
    @PostMapping("/create-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createAdmin(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa użytkownika nie może być pusta");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Hasło musi mieć co najmniej 6 znaków");
        }

        User admin = authService.createAdmin(username, password);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Administrator utworzony pomyślnie");
        response.put("user", authService.mapToUserResponse(admin));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = authService.getAllUsers();
        return ResponseEntity.ok(authService.mapToUserResponseList(users));
    }


    @PostMapping("/users/{userId}/add-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addRoleToUser(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        String roleName = request.get("roleName");
        if (roleName == null || roleName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa roli nie może być pusta");
        }
        User user = authService.addRoleToUser(userId, roleName);
        return ResponseEntity.ok(Map.of(
                "message", "Rola została dodana do użytkownika",
                "user", authService.mapToUserResponse(user)
        ));
    }

    @DeleteMapping("/users/{userId}/remove-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeRoleFromUser(@PathVariable Long userId, @RequestBody Map<String, String> request) {
        String roleName = request.get("roleName");
        if (roleName == null || roleName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa roli nie może być pusta");
        }

        User user = authService.removeRoleFromUser(userId, roleName);
        return ResponseEntity.ok(Map.of(
                "message", "Rola została usunięta z użytkownika",
                "user", authService.mapToUserResponse(user)
        ));
    }

    @PutMapping("/users/{userId}/promote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> promoteToAdmin(@PathVariable Long userId) {
        User user = authService.promoteToAdmin(userId);
        return ResponseEntity.ok(Map.of(
                "message", "Użytkownik został promowany do administratora",
                "user", authService.mapToUserResponse(user)
        ));
    }

    @PutMapping("/users/{userId}/demote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> demoteToUser(@PathVariable Long userId) {
        User user = authService.demoteToUser(userId);
        return ResponseEntity.ok(Map.of(
                "message", "Administrator został zdegradowany do użytkownika",
                "user", authService.mapToUserResponse(user)
        ));
    }

    @DeleteMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        authService.deleteUser(userId);
        return ResponseEntity.ok(Map.of("message", "Użytkownik został usunięty"));
    }
}
