package com.zpwj.fungames.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Games;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = com.zpwj.fungames.Controller.GamesController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GamesControllerIntegrationTest.TestConfig.class)
@SuppressWarnings("unused")
class GamesControllerIntegrationTest {

    @TestConfiguration
    static class TestConfig {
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
    private GamesService gamesService;

    @Autowired
    private UserGameService userGameService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void search_returnsPage() throws Exception {
        Games g = Games.builder().id(10L).title("Zelda").build();
        when(gamesService.search(any(), any(), any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(java.util.List.of(g), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/games").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10));
    }

    @Test
    void get_existing_returnsGame() throws Exception {
        Games g = Games.builder().id(7L).title("Mario").build();
        when(gamesService.get(7L)).thenReturn(Optional.of(g));

        mockMvc.perform(get("/api/games/7").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void get_missing_returns404() throws Exception {
        when(gamesService.get(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/games/99").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

}
