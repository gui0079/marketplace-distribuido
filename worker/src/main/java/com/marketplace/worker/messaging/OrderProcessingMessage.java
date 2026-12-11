package com.marketplace.worker.messaging;

public record OrderProcessingMessage(
        String messageId,
        Long orderId,
        Long checkoutId
) {
}
