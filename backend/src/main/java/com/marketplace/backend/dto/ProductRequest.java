package com.marketplace.backend.dto;

import com.marketplace.backend.entity.ProductCondition;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Nome do produto é obrigatório.")
        @Size(max = 160, message = "Nome deve ter no máximo 160 caracteres.")
        String name,

        @NotBlank(message = "Descrição é obrigatória.")
        String description,

        @NotNull(message = "Preço é obrigatório.")
        @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero.")
        BigDecimal price,

        @NotNull(message = "Quantidade em estoque é obrigatória.")
        @Min(value = 0, message = "Estoque não pode ser negativo.")
        Integer stockQuantity,

        @NotNull(message = "Categoria é obrigatória.")
        Long categoryId,

        @NotNull(message = "Condição do produto é obrigatória (NOVO ou USADO).")
        ProductCondition conditionType
) {
}
