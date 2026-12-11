package com.marketplace.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StoreRequest(
        @NotBlank(message = "Nome da loja é obrigatório.")
        @Size(max = 120, message = "Nome da loja deve ter no máximo 120 caracteres.")
        String name,

        String description
) {
}
