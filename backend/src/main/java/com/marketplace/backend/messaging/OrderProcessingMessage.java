package com.marketplace.backend.messaging;

public record OrderProcessingMessage(
        String messageId,
        Long orderId,
        Long checkoutId
) {
}
