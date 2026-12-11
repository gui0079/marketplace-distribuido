package com.marketplace.backend.dto;

public record AddressResponse(
        Long id,
        String cep,
        String estado,
        String cidade,
        String bairro,
        String rua,
        String numero,
        String complemento
) {
}
