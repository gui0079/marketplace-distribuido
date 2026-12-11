package com.marketplace.backend.dto;

import com.marketplace.backend.entity.Notification;
import com.marketplace.backend.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        NotificationType type,
        String title,
        String message,
        boolean read,
        Long orderId,
        Long productId,
        LocalDateTime createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getType(),
                n.getTitle(),
                n.getMessage(),
                n.isRead(),
                n.getOrderId(),
                n.getProductId(),
                n.getCreatedAt()
        );
    }
}
