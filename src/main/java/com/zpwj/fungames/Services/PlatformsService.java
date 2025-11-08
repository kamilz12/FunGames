package com.zpwj.fungames.Services;

import com.zpwj.fungames.Model.Platforms;
import com.zpwj.fungames.Repository.PlatformsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlatformsService {

    private final PlatformsRepository platformsRepository;

    public List<Platforms> getAllPlatforms() {
        return platformsRepository.findAll();
    }

    public Optional<Platforms> getPlatformById(Long id) {
        return platformsRepository.findById(id);
    }

    public Optional<Platforms> getPlatformByName(String name) {
        return platformsRepository.findByName(name);
    }

    public Platforms createPlatform(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa platformy nie może być pusta!");
        }

        if (platformsRepository.existsByName(name.trim())) {
            throw new IllegalArgumentException("Platforma o nazwie '" + name.trim() + "' już istnieje!");
        }

        Platforms platform = Platforms.builder()
                .name(name.trim())
                .build();

        return platformsRepository.save(platform);
    }

    public Platforms updatePlatform(Long id, String name) {
        Platforms platform = platformsRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Platforma o id " + id + " nie istnieje!"));

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nazwa platformy nie może być pusta!");
        }

        // Sprawdź czy nowa nazwa już nie istnieje (z wyłączeniem tej samej platformy)
        platformsRepository.findByName(name.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new IllegalArgumentException("Platforma o nazwie '" + name + "' już istnieje!");
            }
        });

        platform.setName(name.trim());
        return platformsRepository.save(platform);
    }

    public void deletePlatform(Long id) {
        if (!platformsRepository.existsById(id)) {
            throw new IllegalArgumentException("Platforma o id " + id + " nie istnieje!");
        }
        platformsRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return platformsRepository.existsById(id);
    }

    public boolean existsByName(String name) {
        return platformsRepository.existsByName(name);
    }
}