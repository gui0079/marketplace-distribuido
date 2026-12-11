package com.marketplace.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        List<SellerGroup> sellerGroups,
        BigDecimal totalAmount,
        int totalItems,
        boolean canCheckout,
        List<String> issues
) {
    public record SellerGroup(
            Long sellerId,
            Long storeId,
            String storeName,
            BigDecimal subtotal,
            List<Item> items
    ) {
    }

    public record Item(
            Long id,
            Long productId,
            String productName,
            String imagePath,
            BigDecimal currentUnitPrice,
            Integer quantity,
            BigDecimal subtotal,
            Integer availableStock,
            boolean available,
            String issueMessage
    ) {
    }
}
