package com.marketplace.backend.dto;

import com.marketplace.backend.entity.Order;
import com.marketplace.backend.entity.OrderItem;
import com.marketplace.backend.entity.OrderStatus;
import com.marketplace.backend.entity.Payment;
import com.marketplace.backend.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long checkoutId,
        Long buyerId,
        String buyerName,
        Long sellerId,
        Long storeId,
        String storeName,
        BigDecimal totalAmount,
        OrderStatus status,
        String failureReason,
        boolean stockDeducted,
        boolean stockRestored,
        boolean canCancel,
        PaymentSummary payment,
        ShippingAddressSnapshot shippingAddress,
        List<Item> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record PaymentSummary(
            Long id,
            PaymentStatus status,
            BigDecimal originalAmount,
            BigDecimal refundedAmount,
            BigDecimal netAmount
    ) {
        public static PaymentSummary from(Payment payment) {
            if (payment == null) return null;
            return new PaymentSummary(
                    payment.getId(),
                    payment.getStatus(),
                    payment.getOriginalAmount(),
                    payment.getRefundedAmount(),
                    payment.getNetAmount()
            );
        }
    }

    public record ShippingAddressSnapshot(
            String cep,
            String estado,
            String cidade,
            String bairro,
            String rua,
            String numero,
            String complemento
    ) {
    }

    public record Item(
            Long id,
            Long productId,
            String productName,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal subtotal
    ) {
        public static Item from(OrderItem item) {
            return new Item(
                    item.getId(),
                    item.getProduct().getId(),
                    item.getProductName(),
                    item.getUnitPrice(),
                    item.getQuantity(),
                    item.getSubtotal()
            );
        }
    }

    public static OrderResponse from(Order order, Payment payment) {
        boolean canCancel = order.getStatus() == OrderStatus.AGUARDANDO_PAGAMENTO
                || order.getStatus() == OrderStatus.AGUARDANDO_PROCESSAMENTO
                || order.getStatus() == OrderStatus.CONFIRMADO
                || order.getStatus() == OrderStatus.EM_PREPARACAO;

        var checkout = order.getCheckout();
        ShippingAddressSnapshot addr = new ShippingAddressSnapshot(
                checkout.getShippingCep(),
                checkout.getShippingEstado(),
                checkout.getShippingCidade(),
                checkout.getShippingBairro(),
                checkout.getShippingRua(),
                checkout.getShippingNumero(),
                checkout.getShippingComplemento()
        );

        return new OrderResponse(
                order.getId(),
                checkout.getId(),
                order.getBuyer().getId(),
                order.getBuyer().getName(),
                order.getSeller().getId(),
                order.getStore().getId(),
                order.getStore().getName(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getFailureReason(),
                order.isStockDeducted(),
                order.isStockRestored(),
                canCancel,
                PaymentSummary.from(payment),
                addr,
                order.getItems().stream().map(Item::from).toList(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
