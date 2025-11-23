package com.zpwj.fungames.Response;

/**
 * DTO dla roli użytkownika (do zwracania w API)
 */
public record RoleResponse(
        Long id,
        String name,
        String description
) {
}

