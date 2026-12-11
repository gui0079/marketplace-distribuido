package com.marketplace.backend.controller;

import com.marketplace.backend.dto.CheckoutResponse;
import com.marketplace.backend.security.CustomUserDetails;
import com.marketplace.backend.service.CheckoutService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<CheckoutResponse> createCheckout(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(checkoutService.createCheckout(currentUser.getId()));
    }

    @GetMapping("/{checkoutId}")
    public ResponseEntity<CheckoutResponse> getCheckout(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long checkoutId) {
        return ResponseEntity.ok(checkoutService.getCheckout(currentUser.getId(), checkoutId));
    }
}
