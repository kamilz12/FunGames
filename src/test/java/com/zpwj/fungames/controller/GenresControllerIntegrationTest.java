package com.zpwj.fungames.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Services.GenresService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = com.zpwj.fungames.Controller.GenresController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GenresControllerIntegrationTest.TestConfig.class)
class GenresControllerIntegrationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        public GenresService genresService() {
            return org.mockito.Mockito.mock(GenresService.class);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GenresService genresService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllGenresForGames_returnsList() throws Exception {
        Genres g = Genres.builder().id(1L).name("Action").build();
        when(genresService.getAllGenres()).thenReturn(Arrays.asList(g));

        mockMvc.perform(get("/api/genres/for-games").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("[0].id").value(1));
    }

    @Test
    void getGenreById_notFound_returns404() throws Exception {
        when(genresService.getGenreById(99L)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/api/genres/99").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }
}

