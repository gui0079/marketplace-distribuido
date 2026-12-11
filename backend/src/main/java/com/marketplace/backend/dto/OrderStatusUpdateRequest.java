package com.marketplace.backend.dto;

import com.marketplace.backend.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(
        @NotNull(message = "Novo status é obrigatório.")
        OrderStatus status
) {
}
