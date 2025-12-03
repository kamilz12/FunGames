package com.zpwj.fungames.Services;

import com.zpwj.fungames.Repository.PublisherRepository;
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
class PublisherServiceTest {

    @Mock
    private PublisherRepository publisherRepository;

    @InjectMocks
    private PublisherService publisherService;

    @Test
    void createPublisher_emptyName_throws() {
        assertThrows(IllegalArgumentException.class, () -> publisherService.createPublisher("  "));
    }

    @Test
    void createPublisher_duplicate_throws() {
        when(publisherRepository.existsByName("EA")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> publisherService.createPublisher("EA"));
    }

    @Test
    void getPublisherById_missing_emptyOptional() {
        when(publisherRepository.findById(3L)).thenReturn(Optional.empty());
        assertTrue(publisherService.getPublisherById(3L).isEmpty());
    }
}

