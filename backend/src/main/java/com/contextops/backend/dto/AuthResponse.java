
package com.contextops.backend.dto;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {}
