package com.zpwj.fungames.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.Model.Publisher;
import com.zpwj.fungames.Services.PublisherService;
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

@WebMvcTest(controllers = com.zpwj.fungames.Controller.PublisherController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(PublisherControllerIntegrationTest.TestConfig.class)
class PublisherControllerIntegrationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        public PublisherService publisherService() {
            return org.mockito.Mockito.mock(PublisherService.class);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PublisherService publisherService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllPublishers_returnsList() throws Exception {
        Publisher p = Publisher.builder().id(1L).name("EA").build();
        when(publisherService.getAllPublishers()).thenReturn(Arrays.asList(p));

        mockMvc.perform(get("/api/publishers").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("[0].id").value(1));
    }

    @Test
    void getPublisherById_notFound_returns404() throws Exception {
        when(publisherService.getPublisherById(99L)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/api/publishers/99").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }
}

