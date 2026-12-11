package com.marketplace.worker.service;

import com.marketplace.worker.entity.*;
import com.marketplace.worker.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class OrderProcessingService {

    private static final Logger log = LoggerFactory.getLogger(OrderProcessingService.class);

    private final WorkerOrderRepository orderRepository;
    private final WorkerProductRepository productRepository;
    private final WorkerPaymentRepository paymentRepository;
    private final WorkerRefundRepository refundRepository;
    private final WorkerNotificationRepository notificationRepository;

    public OrderProcessingService(
            WorkerOrderRepository orderRepository,
            WorkerProductRepository productRepository,
            WorkerPaymentRepository paymentRepository,
            WorkerRefundRepository refundRepository,
            WorkerNotificationRepository notificationRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void processOrder(Long orderId) {
        WorkerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalStateException("Pedido #" + orderId + " não encontrado no banco."));

        // Idempotência: ignora se o pedido já foi confirmado, cancelado ou marcado como falhou
        if (!"AGUARDANDO_PROCESSAMENTO".equals(order.getStatus())) {
            log.info("Idempotência: pedido #{} já está no status {}. Ignorando reprocessamento.",
                    orderId, order.getStatus());
            return;
        }

        // Simulação determinística de falha para demonstração acadêmica de Retry, DLQ e Estorno Parcial
        boolean simulateFailure = order.getItems().stream()
                .anyMatch(item -> item.getProductName() != null
                        && item.getProductName().toUpperCase().contains("[FALHA]"));

        if (simulateFailure) {
            throw new RuntimeException("Falha simulada no processamento do pedido #" + orderId + " (gatilho [FALHA]).");
        }

        order.setStatus("CONFIRMADO");
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);

        // Notifica cliente e vendedor sobre confirmação do pedido
        createNotification(
                order.getBuyerId(),
                "PEDIDO_CONFIRMADO",
                "Pedido confirmado",
                String.format("Seu pedido #%d (R$ %.2f) foi processado e confirmado!", order.getId(), order.getTotalAmount()),
                order.getId()
        );
        createNotification(
                order.getSellerId(),
                "PEDIDO_CONFIRMADO",
                "Pedido confirmado para envio",
                String.format("O pedido #%d (R$ %.2f) foi confirmado e já pode ser preparado.", order.getId(), order.getTotalAmount()),
                order.getId()
        );

        log.info("Pedido #{} processado com sucesso -> CONFIRMADO.", orderId);
    }

    @Transactional
    public void handleDefinitiveFailure(Long orderId, String failureReason) {
        WorkerOrder order = orderRepository.findByIdForUpdate(orderId).orElse(null);
        if (order == null) {
            log.warn("Pedido #{} não encontrado ao tratar falha definitiva.", orderId);
            return;
        }

        if (!"AGUARDANDO_PROCESSAMENTO".equals(order.getStatus())) {
            log.info("Idempotência na falha definitiva: pedido #{} já está em {}.", orderId, order.getStatus());
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        order.setStatus("FALHOU");
        order.setFailureReason(failureReason);
        order.setUpdatedAt(now);

        // 1. Devolução idempotente de estoque
        if (order.isStockDeducted() && !order.isStockRestored()) {
            List<WorkerOrderItem> sortedItems = order.getItems().stream()
                    .sorted(Comparator.comparing(WorkerOrderItem::getProductId))
                    .toList();

            for (WorkerOrderItem item : sortedItems) {
                WorkerProduct product = productRepository.findByIdForUpdate(item.getProductId()).orElse(null);
                if (product != null) {
                    product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                    product.setUpdatedAt(now);
                    productRepository.save(product);
                }
            }
            order.setStockRestored(true);
            log.info("Estoque do pedido #{} devolvido com sucesso após falha definitiva.", orderId);
        }

        orderRepository.save(order);

        // 2. Notifica cliente sobre falha do pedido
        createNotification(
                order.getBuyerId(),
                "PEDIDO_FALHOU",
                "Falha no processamento do pedido",
                String.format("O pedido #%d (R$ %.2f) falhou após as tentativas de processamento. %s",
                        order.getId(), order.getTotalAmount(), failureReason),
                order.getId()
        );

        // 3. Estorno simulado idempotente (integral ou parcial)
        WorkerPayment payment = paymentRepository.findByCheckoutIdForUpdate(order.getCheckoutId()).orElse(null);
        if (payment != null && "APROVADO".equals(payment.getStatus()) && !refundRepository.existsByOrderId(order.getId())) {
            BigDecimal refundAmount = order.getTotalAmount();

            WorkerRefund refund = new WorkerRefund();
            refund.setPaymentId(payment.getId());
            refund.setOrderId(order.getId());
            refund.setAmount(refundAmount);
            refund.setReason("FALHA_PROCESSAMENTO");
            refund.setCreatedAt(now);
            refundRepository.save(refund);

            BigDecimal newRefunded = payment.getRefundedAmount().add(refundAmount);
            BigDecimal newNet = payment.getOriginalAmount().subtract(newRefunded);
            if (newNet.compareTo(BigDecimal.ZERO) < 0) {
                newNet = BigDecimal.ZERO;
            }
            payment.setRefundedAmount(newRefunded);
            payment.setNetAmount(newNet);
            payment.setUpdatedAt(now);
            paymentRepository.save(payment);

            createNotification(
                    order.getBuyerId(),
                    "ESTORNO_REALIZADO",
                    "Estorno simulado realizado",
                    String.format("Estorno simulado de R$ %.2f referente ao pedido #%d. Valor líquido do pagamento #%d: R$ %.2f.",
                            refundAmount, order.getId(), payment.getId(), newNet),
                    order.getId()
            );

            log.info("Estorno simulado de R$ {} registrado para pedido #{} (valor líquido do pagamento #{}: R$ {}).",
                    refundAmount, order.getId(), payment.getId(), newNet);
        }

        log.warn("Pedido #{} marcado como FALHOU definitivamente.", orderId);
    }

    private void createNotification(Long userId, String type, String title, String message, Long orderId) {
        WorkerNotification notification = new WorkerNotification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setOrderId(orderId);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }
}
