package com.marketplace.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ProductStockRequest(
        @NotNull(message = "Estoque é obrigatório.")
        @Min(value = 0, message = "Estoque não pode ser negativo.")
        Integer stockQuantity
) {
}
