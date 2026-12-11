package com.marketplace.backend.dto;

import com.marketplace.backend.entity.UserRole;

public record UserResponse(
        Long id,
        String name,
        String email,
        UserRole role,
        StoreResponse store,
        AddressResponse address
) {
}
