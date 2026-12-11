package com.marketplace.backend.service;

import com.marketplace.backend.dto.CheckoutResponse;
import com.marketplace.backend.dto.OrderResponse;
import com.marketplace.backend.entity.*;
import com.marketplace.backend.exception.BusinessException;
import com.marketplace.backend.messaging.OrderMessageProducer;
import com.marketplace.backend.repository.OrderRepository;
import com.marketplace.backend.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final StockService stockService;
    private final OrderMessageProducer orderMessageProducer;
    private final NotificationService notificationService;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            StockService stockService,
            OrderMessageProducer orderMessageProducer,
            NotificationService notificationService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.stockService = stockService;
        this.orderMessageProducer = orderMessageProducer;
        this.notificationService = notificationService;
    }

    @Transactional
    public CheckoutResponse simulatePayment(Long buyerId, Long paymentId, boolean approved) {
        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new BusinessException("Pagamento não encontrado.", HttpStatus.NOT_FOUND));

        Checkout checkout = payment.getCheckout();
        if (!checkout.getBuyer().getId().equals(buyerId)) {
            throw new BusinessException("Você não tem permissão para pagar este checkout.", HttpStatus.FORBIDDEN);
        }

        if (payment.getStatus() != PaymentStatus.PENDENTE) {
            throw new BusinessException("Este pagamento já foi processado (" + payment.getStatus() + ").", HttpStatus.CONFLICT);
        }

        List<Order> orders = orderRepository.findByCheckoutIdOrderByIdAsc(checkout.getId());
        boolean hasAwaitingPaymentOrder = orders.stream()
                .anyMatch(o -> o.getStatus() == OrderStatus.AGUARDANDO_PAGAMENTO);
        if (!hasAwaitingPaymentOrder) {
            throw new BusinessException("Não há pedidos aguardando pagamento neste checkout (todos já foram cancelados).");
        }

        List<Long> orderIdsToPublish = new ArrayList<>();

        if (approved) {
            payment.setStatus(PaymentStatus.APROVADO);
            for (Order order : orders) {
                Order lockedOrder = orderRepository.findByIdForUpdate(order.getId()).orElse(order);
                if (lockedOrder.getStatus() == OrderStatus.AGUARDANDO_PAGAMENTO) {
                    lockedOrder.setStatus(OrderStatus.AGUARDANDO_PROCESSAMENTO);
                    orderRepository.save(lockedOrder);
                    orderIdsToPublish.add(lockedOrder.getId());
                }
            }
            notificationService.notify(
                    checkout.getBuyer(),
                    NotificationType.PAGAMENTO_APROVADO,
                    "Pagamento aprovado",
                    String.format("Seu pagamento #%d no valor de R$ %.2f foi aprovado. Seus pedidos foram enviados para processamento.",
                            payment.getId(), payment.getOriginalAmount()),
                    null,
                    null
            );
        } else {
            payment.setStatus(PaymentStatus.RECUSADO);
            for (Order order : orders) {
                Order lockedOrder = orderRepository.findByIdForUpdate(order.getId()).orElse(order);
                if (lockedOrder.getStatus() == OrderStatus.AGUARDANDO_PAGAMENTO) {
                    lockedOrder.setStatus(OrderStatus.FALHOU);
                    lockedOrder.setFailureReason("Pagamento recusado na simulação.");
                    stockService.restoreOrderStockIfNeeded(lockedOrder);
                    orderRepository.save(lockedOrder);
                }
            }
            notificationService.notify(
                    checkout.getBuyer(),
                    NotificationType.PAGAMENTO_RECUSADO,
                    "Pagamento recusado",
                    String.format("Seu pagamento #%d no valor de R$ %.2f foi recusado. Os pedidos não foram processados.",
                            payment.getId(), payment.getOriginalAmount()),
                    null,
                    null
            );
        }

        paymentRepository.save(payment);

        // Publica mensagens ao RabbitMQ somente após o commit no MySQL para evitar condição de corrida com o Worker
        if (approved && !orderIdsToPublish.isEmpty()) {
            Long checkoutId = checkout.getId();
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    for (Long orderId : orderIdsToPublish) {
                        orderMessageProducer.sendOrderForProcessing(orderId, checkoutId);
                    }
                }
            });
        }

        List<Order> refreshedOrders = orderRepository.findByCheckoutIdOrderByIdAsc(checkout.getId());
        OrderResponse.ShippingAddressSnapshot addr = new OrderResponse.ShippingAddressSnapshot(
                checkout.getShippingCep(),
                checkout.getShippingEstado(),
                checkout.getShippingCidade(),
                checkout.getShippingBairro(),
                checkout.getShippingRua(),
                checkout.getShippingNumero(),
                checkout.getShippingComplemento()
        );

        return new CheckoutResponse(
                checkout.getId(),
                checkout.getTotalAmount(),
                OrderResponse.PaymentSummary.from(payment),
                addr,
                refreshedOrders.stream().map(o -> OrderResponse.from(o, payment)).toList(),
                checkout.getCreatedAt()
        );
    }
}
