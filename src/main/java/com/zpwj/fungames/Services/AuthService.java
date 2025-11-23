package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Role;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Repository.RoleRepository;
import com.zpwj.fungames.Repository.UserRepository;
import com.zpwj.fungames.Request.AuthRequest;
import com.zpwj.fungames.Response.AuthResponse;
import com.zpwj.fungames.Response.RoleResponse;
import com.zpwj.fungames.Response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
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
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik nie istnieje"));

        final String jwt = jwtService.generateToken(userDetails);

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .toList();

        return new AuthResponse(jwt, user.getUsername(), roles);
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

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("Rola ROLE_USER nie została znaleziona w bazie danych"));

        Set<Role> roles = new HashSet<>();
        roles.add(userRole);

        User newUser = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .roles(roles)
                .build();

        userRepository.save(newUser);

        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.username());

        final String jwt = jwtService.generateToken(userDetails);

        List<String> userRoles = List.of("ROLE_USER");

        return new AuthResponse(jwt, newUser.getUsername(), userRoles);
    }

    // ============= METODY ADMINISTRACYJNE =============

    /**
     * Tworzy nowego administratora
     */
    public User createAdmin(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Użytkownik o nazwie: " + username + " już istnieje!");
        }

        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new IllegalStateException("Rola ROLE_ADMIN nie została znaleziona w bazie danych"));

        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);

        User admin = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .roles(roles)
                .build();

        return userRepository.save(admin);
    }

    /**
     * Pobiera wszystkich użytkowników
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Dodaje rolę do użytkownika
     */
    public User addRoleToUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik nie został znaleziony"));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Rola " + roleName + " nie została znaleziona"));

        user.getRoles().add(role);
        return userRepository.save(user);
    }

    /**
     * Usuwa rolę użytkownika
     */
    public User removeRoleFromUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Użytkownik nie został znaleziony"));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Rola " + roleName + " nie została znaleziona"));

        user.getRoles().remove(role);
        return userRepository.save(user);
    }

    /**
     * Promuje użytkownika do roli administratora (dodaje rolę ADMIN)
     */
    public User promoteToAdmin(Long userId) {
        return addRoleToUser(userId, "ROLE_ADMIN");
    }

    /**
     * Degraduje administratora do roli użytkownika (usuwa rolę ADMIN)
     */
    public User demoteToUser(Long userId) {
        return removeRoleFromUser(userId, "ROLE_ADMIN");
    }

    /**
     * Usuwa użytkownika
     */
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("Użytkownik nie został znaleziony");
        }
        userRepository.deleteById(userId);
    }

    // ============= METODY POMOCNICZE (MAPOWANIE) =============

    /**
     * Mapuje User na UserResponse DTO
     */
    public UserResponse mapToUserResponse(User user) {
        Set<RoleResponse> roleResponses = user.getRoles().stream()
                .map(this::mapToRoleResponse)
                .collect(java.util.stream.Collectors.toSet());

        return new UserResponse(user.getId(), user.getUsername(), roleResponses);
    }

    /**
     * Mapuje Role na RoleResponse DTO
     */
    public RoleResponse mapToRoleResponse(Role role) {
        return new RoleResponse(role.getId(), role.getName(), role.getDescription());
    }

    /**
     * Mapuje listę User na listę UserResponse DTO
     */
    public List<UserResponse> mapToUserResponseList(List<User> users) {
        return users.stream()
                .map(this::mapToUserResponse)
                .collect(java.util.stream.Collectors.toList());
    }
}


