package com.marketplace.backend.controller;

import com.marketplace.backend.dto.ProductRequest;
import com.marketplace.backend.dto.ProductResponse;
import com.marketplace.backend.dto.ProductStatusRequest;
import com.marketplace.backend.dto.ProductStockRequest;
import com.marketplace.backend.security.CustomUserDetails;
import com.marketplace.backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/seller/products")
public class SellerProductController {

    private final ProductService productService;

    public SellerProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> listMine(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(productService.listSellerProducts(currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getMine(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id) {
        return ResponseEntity.ok(productService.getSellerProduct(currentUser.getId(), id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(currentUser.getId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(currentUser.getId(), id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateStatus(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @Valid @RequestBody ProductStatusRequest request) {
        return ResponseEntity.ok(productService.updateStatus(currentUser.getId(), id, request.status()));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductResponse> updateStock(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @Valid @RequestBody ProductStockRequest request) {
        return ResponseEntity.ok(productService.updateStock(currentUser.getId(), id, request.stockQuantity()));
    }

    @PostMapping("/{id}/images")
    public ResponseEntity<ProductResponse> uploadImages(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files) {
        return ResponseEntity.ok(productService.uploadImages(currentUser.getId(), id, files));
    }

    @DeleteMapping("/{id}/images/{imageId}")
    public ResponseEntity<ProductResponse> deleteImage(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @PathVariable Long imageId) {
        return ResponseEntity.ok(productService.deleteImage(currentUser.getId(), id, imageId));
    }
}
