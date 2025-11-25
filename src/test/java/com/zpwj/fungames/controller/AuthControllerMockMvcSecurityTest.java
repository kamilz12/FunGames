package com.zpwj.fungames.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Services.AuthService;
import com.zpwj.fungames.Services.GamesService;
import com.zpwj.fungames.Services.UserGameService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {com.zpwj.fungames.Controller.AuthController.class, com.zpwj.fungames.Controller.GamesController.class})
@AutoConfigureMockMvc
@Import(AuthControllerMockMvcSecurityTest.TestConfig.class)

class AuthControllerMockMvcSecurityTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        public AuthService authService() {
            return Mockito.mock(AuthService.class);
        }

        @Bean
        public GamesService gamesService() {
            return Mockito.mock(GamesService.class);
        }

        @Bean
        public UserGameService userGameService() {
            return Mockito.mock(UserGameService.class);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private GamesService gamesService;

    @Autowired
    private UserGameService userGameService;

    @Test
    void whenNoUser_thenAccessToProtectedEndpointIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/games").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user", roles = {"USER"})
    void whenWithMockUser_thenAccessToProtectedEndpointIsAllowed() throws Exception {
        mockMvc.perform(get("/api/games").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
