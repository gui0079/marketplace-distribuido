package com.marketplace.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
        @NotNull(message = "Produto é obrigatório.")
        Long productId,

        @NotNull(message = "Quantidade é obrigatória.")
        @Min(value = 1, message = "Quantidade mínima é 1.")
        Integer quantity
) {
}
