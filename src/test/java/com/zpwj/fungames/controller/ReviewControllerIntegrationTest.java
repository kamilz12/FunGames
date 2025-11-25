package com.zpwj.fungames.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zpwj.fungames.FunGamesApplication;
import com.zpwj.fungames.Model.Review;
import com.zpwj.fungames.Model.User;
import com.zpwj.fungames.Services.ReviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = com.zpwj.fungames.Controller.ReviewController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = FunGamesApplication.class)
@Import(ReviewControllerIntegrationTest.TestConfig.class)
@SuppressWarnings("unused")
class ReviewControllerIntegrationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        public ReviewService reviewService() {
            return org.mockito.Mockito.mock(ReviewService.class);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllReviews_returnsList() throws Exception {
        Review r = Review.builder().id(1L).name("Good").build();
        when(reviewService.getAllReviews()).thenReturn(java.util.List.of(r));

        mockMvc.perform(get("/api/reviews").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("[0].id").value(1));
    }

    @Test
    void createReview_requiresAuth() throws Exception {
        // POST /api/reviews/game/{gameId} requires AuthenticationPrincipal - provide domain User as principal
        String body = "{\"name\":\"X\",\"content\":\"Y\",\"rating\":8}";

        User domainUser = User.builder().id(1L).username("user").password("pass").build();

        when(reviewService.createReviewForGame(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyFloat(), org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.eq(1L)))
                .thenReturn(Review.builder().id(5L).name("X").build());

        org.springframework.security.core.context.SecurityContext sc = new org.springframework.security.core.context.SecurityContextImpl();
        sc.setAuthentication(new UsernamePasswordAuthenticationToken(domainUser, "pass", domainUser.getAuthorities()));

        try {
            SecurityContextHolder.setContext(sc);
            mockMvc.perform(post("/api/reviews/game/2")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(5));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
