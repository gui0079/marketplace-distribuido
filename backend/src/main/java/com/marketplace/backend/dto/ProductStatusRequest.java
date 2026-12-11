package com.marketplace.backend.dto;

import com.marketplace.backend.entity.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record ProductStatusRequest(
        @NotNull(message = "Status é obrigatório (ATIVO ou INATIVO).")
        ProductStatus status
) {
}
