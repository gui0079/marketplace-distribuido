package com.marketplace.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CheckoutResponse(
        Long checkoutId,
        BigDecimal totalAmount,
        OrderResponse.PaymentSummary payment,
        OrderResponse.ShippingAddressSnapshot shippingAddress,
        List<OrderResponse> orders,
        LocalDateTime createdAt
) {
}
