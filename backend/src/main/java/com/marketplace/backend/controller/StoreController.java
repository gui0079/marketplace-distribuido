package com.marketplace.backend.controller;

import com.marketplace.backend.dto.PageResponse;
import com.marketplace.backend.dto.ProductResponse;
import com.marketplace.backend.dto.StoreRequest;
import com.marketplace.backend.dto.StoreResponse;
import com.marketplace.backend.security.CustomUserDetails;
import com.marketplace.backend.service.ProductService;
import com.marketplace.backend.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stores")
public class StoreController {

    private final StoreService storeService;
    private final ProductService productService;

    public StoreController(StoreService storeService, ProductService productService) {
        this.storeService = storeService;
        this.productService = productService;
    }

    @GetMapping("/me")
    public ResponseEntity<StoreResponse> getMyStore(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(storeService.getMyStore(currentUser.getId()));
    }

    @PutMapping("/me")
    public ResponseEntity<StoreResponse> updateMyStore(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody StoreRequest request) {
        return ResponseEntity.ok(storeService.updateMyStore(currentUser.getId(), request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StoreResponse> getPublicStore(@PathVariable Long id) {
        return ResponseEntity.ok(storeService.getPublicStore(id));
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<PageResponse<ProductResponse>> getStoreProducts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(productService.getStorePublicProducts(id, page, size));
    }
}
