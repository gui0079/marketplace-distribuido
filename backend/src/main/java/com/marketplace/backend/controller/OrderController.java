package com.marketplace.backend.controller;

import com.marketplace.backend.dto.OrderResponse;
import com.marketplace.backend.security.CustomUserDetails;
import com.marketplace.backend.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/my")
    public ResponseEntity<List<OrderResponse>> myOrders(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(orderService.listBuyerOrders(currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getDetail(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderDetail(currentUser.getId(), id));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(currentUser.getId(), id));
    }
}
