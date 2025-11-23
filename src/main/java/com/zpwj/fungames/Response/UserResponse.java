package com.zpwj.fungames.Response;

import java.util.Set;


public record UserResponse(
        Long id,
        String username,
        Set<RoleResponse> roles
) {
}

