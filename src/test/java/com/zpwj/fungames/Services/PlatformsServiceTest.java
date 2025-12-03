package com.zpwj.fungames.Services;

import com.zpwj.fungames.Repository.PlatformsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlatformsServiceTest {

    @Mock
    private PlatformsRepository platformsRepository;

    @InjectMocks
    private PlatformsService platformsService;

    @Test
    void createPlatform_emptyName_throws() {
        assertThrows(IllegalArgumentException.class, () -> platformsService.createPlatform("  "));
    }

    @Test
    void createPlatform_duplicate_throws() {
        when(platformsRepository.existsByName("PC")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> platformsService.createPlatform("PC"));
    }

    @Test
    void getPlatformById_missing_emptyOptional() {
        when(platformsRepository.findById(2L)).thenReturn(Optional.empty());
        assertTrue(platformsService.getPlatformById(2L).isEmpty());
    }
}

