package com.zpwj.fungames;

import com.zpwj.fungames.Model.Role;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Repository.RoleRepository;
import com.zpwj.fungames.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Klasa inicjalizująca bazę danych przy starcie aplikacji.
 * Tworzy domyślne role i administratora, jeśli nie istnieją.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Tworzenie domyślnych ról
        createRoleIfNotExists("ROLE_USER", "Standardowy użytkownik");
        createRoleIfNotExists("ROLE_ADMIN", "Administrator systemu");

        // Sprawdź, czy istnieje już administrator
        if (userRepository.findByUsername("admin").isEmpty()) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseThrow(() -> new IllegalStateException("Rola ROLE_ADMIN nie została utworzona"));

            Set<Role> roles = new HashSet<>();
            roles.add(adminRole);

            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .roles(roles)
                    .build();

            userRepository.save(admin);
            log.info("====================================");
            log.info("Domyślny administrator został utworzony:");
            log.info("Username: admin");
            log.info("Password: admin123");
            log.info("ZMIEŃ TO HASŁO W ŚRODOWISKU PRODUKCYJNYM!");
            log.info("====================================");
        } else {
            log.info("Administrator już istnieje w bazie danych");
        }
    }

    private void createRoleIfNotExists(String roleName, String description) {
        if (!roleRepository.existsByName(roleName)) {
            Role role = Role.builder()
                    .name(roleName)
                    .description(description)
                    .build();
            roleRepository.save(role);
            log.info("Utworzono rolę: {}", roleName);
        }
    }
}

