package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Games;
import com.zpwj.fungames.Repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GamesServiceTest {

    @Mock
    private GamesRepository gamesRepository;
    @Mock
    private GenresRepository genresRepository;
    @Mock
    private PlatformsRepository platformsRepository;
    @Mock
    private PublisherRepository publisherRepository;
    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private UserGameRepository userGameRepository;

    @InjectMocks
    private GamesService gamesService;

    @Test
    void search_validRange_callsRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Games g = Games.builder().id(1L).title("Test").build();
        Page<Games> page = new PageImpl<>(Arrays.asList(g));

        when(gamesRepository.findAll((Specification<Games>) any(), eq(pageable))).thenReturn(page);

        Page<Games> result = gamesService.search("Test", null, null, 2000, 2020, null, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(gamesRepository, times(1)).findAll((Specification<Games>) any(), eq(pageable));
    }

    @Test
    void search_invalidYearRange_throws() {
        Pageable pageable = PageRequest.of(0, 10);
        assertThrows(IllegalArgumentException.class, () ->
                gamesService.search(null, null, null, 2020, 2000, null, null, pageable)
        );
        verifyNoInteractions(gamesRepository);
    }

    @Test
    void get_existingId_returnsOptional() {
        Games g = Games.builder().id(5L).title("X").build();
        when(gamesRepository.findById(5L)).thenReturn(Optional.of(g));

        Optional<Games> res = gamesService.get(5L);
        assertTrue(res.isPresent());
        assertEquals(5L, res.get().getId());
    }

    @Test
    void create_missingGenre_throws() {
        when(genresRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () ->
                gamesService.create("T", "D", 2020, 1L, 1L, null)
        );
    }

}
