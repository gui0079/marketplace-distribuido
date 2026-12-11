package com.marketplace.backend.service;

import com.marketplace.backend.entity.*;
import com.marketplace.backend.repository.PaymentRepository;
import com.marketplace.backend.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class RefundService {

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationService notificationService;

    public RefundService(
            RefundRepository refundRepository,
            PaymentRepository paymentRepository,
            NotificationService notificationService) {
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.notificationService = notificationService;
    }

    /**
     * Realiza estorno simulado (integral ou parcial) de forma idempotente para um pedido.
     */
    @Transactional
    public boolean refundOrderIfApprovedAndNotRefunded(Order order, RefundReason reason) {
        Payment payment = paymentRepository.findByCheckoutIdForUpdate(order.getCheckout().getId()).orElse(null);
        if (payment == null || payment.getStatus() != PaymentStatus.APROVADO) {
            return false;
        }

        if (refundRepository.existsByOrderId(order.getId())) {
            return false;
        }

        BigDecimal refundAmount = order.getTotalAmount();
        Refund refund = new Refund();
        refund.setPayment(payment);
        refund.setOrder(order);
        refund.setAmount(refundAmount);
        refund.setReason(reason);
        refundRepository.save(refund);

        BigDecimal newRefunded = payment.getRefundedAmount().add(refundAmount);
        BigDecimal newNet = payment.getOriginalAmount().subtract(newRefunded);
        if (newNet.compareTo(BigDecimal.ZERO) < 0) {
            newNet = BigDecimal.ZERO;
        }

        payment.setRefundedAmount(newRefunded);
        payment.setNetAmount(newNet);
        paymentRepository.save(payment);

        notificationService.notify(
                order.getBuyer(),
                NotificationType.ESTORNO_REALIZADO,
                "Estorno simulado realizado",
                String.format("Estorno simulado de R$ %.2f referente ao pedido #%d. Valor líquido do pagamento #%d: R$ %.2f.",
                        refundAmount, order.getId(), payment.getId(), newNet),
                order.getId(),
                null
        );
        return true;
    }
}
