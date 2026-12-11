package com.marketplace.backend.service;

import com.marketplace.backend.entity.Order;
import com.marketplace.backend.entity.OrderItem;
import com.marketplace.backend.entity.Product;
import com.marketplace.backend.repository.OrderRepository;
import com.marketplace.backend.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class StockService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public StockService(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Devolve o estoque dos itens de um pedido de forma idempotente.
     * Deve ser chamado com o pedido já bloqueado (ou dentro da mesma transação de lock).
     */
    @Transactional
    public boolean restoreOrderStockIfNeeded(Order order) {
        if (!order.isStockDeducted() || order.isStockRestored()) {
            return false;
        }

        List<OrderItem> sortedItems = order.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        for (OrderItem item : sortedItems) {
            Product product = productRepository.findByIdForUpdate(item.getProduct().getId()).orElse(null);
            if (product != null) {
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);
            }
        }

        order.setStockRestored(true);
        orderRepository.save(order);
        return true;
    }
}
