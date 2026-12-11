package com.marketplace.backend.entity;

public enum OrderStatus {
    AGUARDANDO_PAGAMENTO,
    AGUARDANDO_PROCESSAMENTO,
    CONFIRMADO,
    EM_PREPARACAO,
    ENVIADO,
    ENTREGUE,
    FALHOU,
    CANCELADO
}
