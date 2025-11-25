package com.zpwj.fungames.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.Services.PlatformsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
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

@WebMvcTest(controllers = com.zpwj.fungames.Controller.PlatformsController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(PlatformsControllerIntegrationTest.TestConfig.class)
class PlatformsControllerIntegrationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        public PlatformsService platformsService() {
            return org.mockito.Mockito.mock(PlatformsService.class);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlatformsService platformsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllPlatforms_returnsList() throws Exception {
        Platforms p = Platforms.builder().id(1L).name("PC").build();
        when(platformsService.getAllPlatforms()).thenReturn(Arrays.asList(p));

        mockMvc.perform(get("/api/platforms").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("[0].id").value(1));
    }

    @Test
    void getPlatformById_notFound_returns404() throws Exception {
        when(platformsService.getPlatformById(99L)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/api/platforms/99").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }
}

