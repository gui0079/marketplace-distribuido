package com.marketplace.backend.dto;

import com.marketplace.backend.entity.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank(message = "CEP é obrigatório.")
        @Size(max = 15)
        String cep,

        @NotBlank(message = "Estado é obrigatório.")
        @Size(max = 50)
        String estado,

        @NotBlank(message = "Cidade é obrigatória.")
        @Size(max = 100)
        String cidade,

        @NotBlank(message = "Bairro é obrigatório.")
        @Size(max = 100)
        String bairro,

        @NotBlank(message = "Rua é obrigatória.")
        @Size(max = 150)
        String rua,

        @NotBlank(message = "Número é obrigatório.")
        @Size(max = 30)
        String numero,

        @Size(max = 120)
        String complemento
) {
    public static AddressResponse toResponse(Address address) {
        if (address == null) {
            return null;
        }
        return new AddressResponse(
                address.getId(),
                address.getCep(),
                address.getEstado(),
                address.getCidade(),
                address.getBairro(),
                address.getRua(),
                address.getNumero(),
                address.getComplemento()
        );
    }
}
