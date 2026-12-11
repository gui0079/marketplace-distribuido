package com.marketplace.backend.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
