package com.marketplace.backend.controller;

import com.marketplace.backend.dto.OrderResponse;
import com.marketplace.backend.dto.OrderStatusUpdateRequest;
import com.marketplace.backend.security.CustomUserDetails;
import com.marketplace.backend.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seller/orders")
public class SellerOrderController {

    private final OrderService orderService;

    public SellerOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> listReceived(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(orderService.listSellerOrders(currentUser.getId()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateSellerOrderStatus(currentUser.getId(), id, request.status()));
    }
}
