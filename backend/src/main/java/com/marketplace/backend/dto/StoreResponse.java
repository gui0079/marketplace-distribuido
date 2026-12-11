package com.marketplace.backend.dto;

import com.marketplace.backend.entity.Store;

public record StoreResponse(
        Long id,
        Long sellerId,
        String sellerName,
        String name,
        String description
) {
    public static StoreResponse from(Store store) {
        if (store == null) {
            return null;
        }
        return new StoreResponse(
                store.getId(),
                store.getUser().getId(),
                store.getUser().getName(),
                store.getName(),
                store.getDescription()
        );
    }
}
