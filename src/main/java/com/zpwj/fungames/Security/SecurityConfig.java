package com.zpwj.fungames.Security;

import com.zpwj.fungames.Repository.UserRepository;
import com.zpwj.fungames.Services.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SOLID Principles Applied:
 * - SRP (Single Responsibility Principle): Odpowiada TYLKO za konfigurację bezpieczeństwa
 * - DIP (Dependency Inversion Principle): Wszystkie zależności przez abstrakcje (interfejsy)
 * - LSP (Liskov Substitution Principle): Implementacje UserDetailsService i AuthenticationProvider
 *   mogą być podstawione przez inne implementacje
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {

    // DIP: Zależność od abstrakcji Repository
    private final UserRepository userRepository;

    // DIP: Metoda zwraca SecurityFilterChain i przyjmuje abstrakcje jako parametry
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthFilter, AuthenticationProvider authenticationProvider) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register",
                                // Swagger/OpenAPI endpoints
                                "/api/v3/api-docs/**",
                                "/api/swagger-ui/**",
                                "/api/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                // Vaadin internal requests
                                "/VAADIN/**",
                                "/vaadinServlet/**",
                                "/frontend/**",
                                "/frontend-es5/**",
                                "/frontend-es6/**",
                                "/?v-r=*",
                                "/favicon.ico",
                                "/robots.txt",
                                "/manifest.webmanifest",
                                "/sw.js",
                                "/offline.html",
                                "/offline-page.html",
                                "/icons/**",
                                "/images/**",
                                "/styles/**",
                                "/h2-console/**",
                                // Vaadin routes (frontend views)
                                "/login",
                                "/register",
                                "/",
                                "/genres",
                                "/platforms",
                                "/publishers",
                                "/games",
                                "/reviews",
                                "/library"
                        ).permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // DIP: Zależności wstrzykiwane przez parametry
    @Bean
    public JwtAuthenticationFilter jwtAuthFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        return new JwtAuthenticationFilter(jwtService, userDetailsService);
    }

    // LSP: Nasza implementacja UserDetailsService może być użyta wszędzie,
    // gdzie oczekiwany jest UserDetailsService (zgodność z kontraktem interfejsu)
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Użytkownik nie został znaleziony"));
    }

    // DIP: Zwracamy AuthenticationProvider (abstrakcję), nie konkretną implementację
    // LSP: DaoAuthenticationProvider podstawiamy jako AuthenticationProvider
    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);

        return authProvider; // Zwracamy jako abstrakcję
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}






