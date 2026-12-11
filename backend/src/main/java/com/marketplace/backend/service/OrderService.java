package com.marketplace.backend.service;

import com.marketplace.backend.dto.OrderResponse;
import com.marketplace.backend.entity.*;
import com.marketplace.backend.exception.BusinessException;
import com.marketplace.backend.repository.OrderRepository;
import com.marketplace.backend.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final StockService stockService;
    private final RefundService refundService;
    private final NotificationService notificationService;

    public OrderService(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            StockService stockService,
            RefundService refundService,
            NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.stockService = stockService;
        this.refundService = refundService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listBuyerOrders(Long buyerId) {
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId).stream()
                .map(this::toOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listSellerOrders(Long sellerId) {
        return orderRepository.findBySellerIdOrderByCreatedAtDesc(sellerId).stream()
                .map(this::toOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderDetail(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("Pedido não encontrado.", HttpStatus.NOT_FOUND));

        boolean isBuyer = order.getBuyer().getId().equals(userId);
        boolean isSeller = order.getSeller().getId().equals(userId);
        if (!isBuyer && !isSeller) {
            throw new BusinessException("Você não tem permissão para visualizar este pedido.", HttpStatus.FORBIDDEN);
        }

        return toOrderResponse(order);
    }

    @Transactional
    public OrderResponse updateSellerOrderStatus(Long sellerId, Long orderId, OrderStatus nextStatus) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new BusinessException("Pedido não encontrado.", HttpStatus.NOT_FOUND));

        if (!order.getSeller().getId().equals(sellerId)) {
            throw new BusinessException("Você não tem permissão para atualizar pedidos de outra loja.", HttpStatus.FORBIDDEN);
        }

        OrderStatus current = order.getStatus();
        boolean validTransition =
                (current == OrderStatus.CONFIRMADO && nextStatus == OrderStatus.EM_PREPARACAO)
                || (current == OrderStatus.EM_PREPARACAO && nextStatus == OrderStatus.ENVIADO)
                || (current == OrderStatus.ENVIADO && nextStatus == OrderStatus.ENTREGUE);

        if (!validTransition) {
            throw new BusinessException(
                    "Transição de status inválida: não é possível alterar de " + current + " para " + nextStatus + "."
            );
        }

        order.setStatus(nextStatus);
        orderRepository.save(order);

        if (nextStatus == OrderStatus.ENVIADO) {
            notificationService.notify(
                    order.getBuyer(),
                    NotificationType.PEDIDO_ENVIADO,
                    "Pedido enviado",
                    "Seu pedido #" + order.getId() + " da loja \"" + order.getStore().getName() + "\" foi marcado como Enviado.",
                    order.getId(),
                    null
            );
        } else if (nextStatus == OrderStatus.ENTREGUE) {
            notificationService.notify(
                    order.getBuyer(),
                    NotificationType.PEDIDO_ENTREGUE,
                    "Pedido entregue",
                    "Seu pedido #" + order.getId() + " da loja \"" + order.getStore().getName() + "\" foi marcado como Entregue.",
                    order.getId(),
                    null
            );
        }

        return toOrderResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new BusinessException("Pedido não encontrado.", HttpStatus.NOT_FOUND));

        boolean isBuyer = order.getBuyer().getId().equals(userId);
        boolean isSeller = order.getSeller().getId().equals(userId);
        if (!isBuyer && !isSeller) {
            throw new BusinessException("Você não tem permissão para cancelar este pedido.", HttpStatus.FORBIDDEN);
        }

        OrderStatus status = order.getStatus();
        boolean cancellable = status == OrderStatus.AGUARDANDO_PAGAMENTO
                || status == OrderStatus.AGUARDANDO_PROCESSAMENTO
                || status == OrderStatus.CONFIRMADO
                || status == OrderStatus.EM_PREPARACAO;

        if (!cancellable) {
            throw new BusinessException("Não é possível cancelar um pedido no status " + status + ".");
        }

        order.setStatus(OrderStatus.CANCELADO);
        orderRepository.save(order);

        // Devolução idempotente de estoque
        stockService.restoreOrderStockIfNeeded(order);

        // Se o pagamento ainda está PENDENTE, ajusta o valor a pagar removendo este pedido cancelado
        if (status == OrderStatus.AGUARDANDO_PAGAMENTO) {
            Payment pendingPayment = paymentRepository.findByCheckoutIdForUpdate(order.getCheckout().getId()).orElse(null);
            if (pendingPayment != null && pendingPayment.getStatus() == PaymentStatus.PENDENTE) {
                var adjusted = pendingPayment.getOriginalAmount().subtract(order.getTotalAmount());
                if (adjusted.signum() < 0) {
                    adjusted = java.math.BigDecimal.ZERO;
                }
                pendingPayment.setOriginalAmount(adjusted);
                pendingPayment.setNetAmount(adjusted);
                paymentRepository.save(pendingPayment);
            }
        }

        // Estorno simulado idempotente caso pagamento já tenha sido aprovado
        refundService.refundOrderIfApprovedAndNotRefunded(order, RefundReason.CANCELAMENTO);

        // Notifica a outra parte envolvida
        User otherParty = isBuyer ? order.getSeller() : order.getBuyer();
        String cancelledBy = isBuyer ? "pelo cliente" : "pelo vendedor";
        notificationService.notify(
                otherParty,
                NotificationType.PEDIDO_CANCELADO,
                "Pedido cancelado",
                "O pedido #" + order.getId() + " foi cancelado " + cancelledBy + ".",
                order.getId(),
                null
        );

        return toOrderResponse(order);
    }

    private OrderResponse toOrderResponse(Order order) {
        Payment payment = paymentRepository.findByCheckoutId(order.getCheckout().getId()).orElse(null);
        return OrderResponse.from(order, payment);
    }
}
