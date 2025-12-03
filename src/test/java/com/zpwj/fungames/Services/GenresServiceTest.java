package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Genres;
import com.zpwj.fungames.Repository.GenresRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenresServiceTest {

    @Mock
    private GenresRepository genresRepository;

    @InjectMocks
    private GenresService genresService;

    @Test
    void getAllGenres_returnsList() {
        Genres g1 = Genres.builder().id(1L).name("Action").build();
        when(genresRepository.findAll()).thenReturn(Arrays.asList(g1));

        assertEquals(1, genresService.getAllGenres().size());
    }

    @Test
    void createGenre_emptyName_throws() {
        assertThrows(IllegalArgumentException.class, () -> genresService.createGenre("  "));
    }

    @Test
    void createGenre_duplicate_throws() {
        when(genresRepository.existsByName("Action")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> genresService.createGenre("Action"));
    }

    @Test
    void getGenreById_missing_emptyOptional() {
        when(genresRepository.findById(5L)).thenReturn(Optional.empty());
        assertTrue(genresService.getGenreById(5L).isEmpty());
    }
}

