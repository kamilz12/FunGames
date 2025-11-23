package com.zpwj.fungames.Response;

import java.util.Set;

/**
 * DTO dla użytkownika (do zwracania w API)
 */
public record UserResponse(
        Long id,
        String username,
        Set<RoleResponse> roles
) {
}

