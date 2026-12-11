package com.marketplace.backend.controller;

import com.marketplace.backend.dto.CheckoutResponse;
import com.marketplace.backend.dto.PaymentSimulationRequest;
import com.marketplace.backend.security.CustomUserDetails;
import com.marketplace.backend.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{paymentId}/simulate")
    public ResponseEntity<CheckoutResponse> simulate(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long paymentId,
            @Valid @RequestBody PaymentSimulationRequest request) {
        return ResponseEntity.ok(paymentService.simulatePayment(currentUser.getId(), paymentId, request.approved()));
    }
}
