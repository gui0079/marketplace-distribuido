package com.marketplace.backend.dto;

import com.marketplace.backend.entity.Product;
import com.marketplace.backend.entity.ProductCondition;
import com.marketplace.backend.entity.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        boolean available,
        ProductCondition conditionType,
        ProductStatus status,
        Long categoryId,
        String categoryName,
        Long sellerId,
        String sellerName,
        Long storeId,
        String storeName,
        String storeDescription,
        List<ProductImageResponse> images,
        LocalDateTime createdAt
) {
    public static ProductResponse from(Product product) {
        List<ProductImageResponse> imageResponses = product.getImages().stream()
                .map(ProductImageResponse::from)
                .toList();

        boolean available = product.getStatus() == ProductStatus.ATIVO && product.getStockQuantity() > 0;

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                available,
                product.getConditionType(),
                product.getStatus(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getSeller().getId(),
                product.getSeller().getName(),
                product.getStore().getId(),
                product.getStore().getName(),
                product.getStore().getDescription(),
                imageResponses,
                product.getCreatedAt()
        );
    }
}
