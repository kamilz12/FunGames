package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Publisher;
import com.zpwj.fungames.Repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PublisherService {

    private final PublisherRepository publisherRepository;

    public List<Publisher> getAllPublishers() {
        return publisherRepository.findAll();
    }

    public Optional<Publisher> getPublisherById(Long id) {
        return publisherRepository.findById(id);
    }

    public Optional<Publisher> getPublisherByName(String name) {
        return publisherRepository.findByName(name);
    }

    public Publisher createPublisher(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa wydawcy nie może być pusta!");
        }

        if (publisherRepository.existsByName(name.trim())) {
            throw new IllegalArgumentException("Wydawca o nazwie '" + name.trim() + "' już istnieje!");
        }

        Publisher publisher = Publisher.builder()
                .name(name.trim())
                .build();

        return publisherRepository.save(publisher);
    }

    public Publisher updatePublisher(Long id, String name) {
        Publisher publisher = publisherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Wydawca o id " + id + " nie istnieje!"));

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa wydawcy nie może być pusta!");
        }

        // Sprawdź czy nowa nazwa już nie istnieje (z wyłączeniem tego samego wydawcy)
        publisherRepository.findByName(name.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("Wydawca o nazwie '" + name + "' już istnieje!");
            }
        });

        publisher.setName(name.trim());
        return publisherRepository.save(publisher);
    }

    public void deletePublisher(Long id) {
        if (!publisherRepository.existsById(id)) {
            throw new IllegalArgumentException("Wydawca o id " + id + " nie istnieje!");
        }
        publisherRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return publisherRepository.existsById(id);
    }

    public boolean existsByName(String name) {
        return publisherRepository.existsByName(name);
    }
}

