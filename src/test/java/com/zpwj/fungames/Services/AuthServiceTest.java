package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Role;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Repository.RoleRepository;
import com.zpwj.fungames.Repository.UserRepository;
import com.zpwj.fungames.Request.AuthRequest;
import com.zpwj.fungames.Response.AuthResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserDetailsService userDetailsService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setup() {
    }

    @Test
    void register_success_returnsAuthResponse() {
        AuthRequest req = new AuthRequest("newuser", "password");
        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        Role role = Role.builder().id(1L).name("ROLE_USER").description("desc").build();
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(userDetailsService.loadUserByUsername("newuser")).thenReturn(mock(UserDetails.class));
        when(jwtService.generateToken(any())).thenReturn("token-123");

        AuthResponse res = authService.register(req);

        assertNotNull(res);
        assertEquals("newuser", res.username());
        assertEquals(1, res.roles().size());
        assertEquals("token-123", res.token());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_existingUser_throws() {
        AuthRequest req = new AuthRequest("existing", "password");
        when(userRepository.findByUsername("existing")).thenReturn(Optional.of(User.builder().username("existing").build()));

        assertThrows(IllegalArgumentException.class, () -> authService.register(req));
    }

    @Test
    void login_success_returnsAuthResponse() {
        AuthRequest req = new AuthRequest("u", "p");
        // do not throw from authenticationManager.authenticate
        User user = User.builder().username("u").password("enc").roles(Set.of()).build();
        when(userRepository.findByUsername("u")).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername("u")).thenReturn(mock(UserDetails.class));
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        AuthResponse res = authService.login(req);

        assertNotNull(res);
        assertEquals("u", res.username());
        assertEquals("jwt-token", res.token());
    }

    @Test
    void login_badCredentials_throws() {
        AuthRequest req = new AuthRequest("bad", "bad");
        doThrow(new org.springframework.security.core.AuthenticationException("bad") {
        }).when(authenticationManager).authenticate(any());
        assertThrows(org.springframework.security.core.AuthenticationException.class, () -> authService.login(req));
    }
}

