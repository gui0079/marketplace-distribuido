package com.marketplace.backend.dto;

import jakarta.validation.constraints.NotNull;

public record PaymentSimulationRequest(
        @NotNull(message = "Informe se o pagamento deve ser aprovado (true) ou recusado (false).")
        Boolean approved
) {
}
