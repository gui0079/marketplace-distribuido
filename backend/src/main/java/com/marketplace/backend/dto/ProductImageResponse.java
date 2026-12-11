package com.marketplace.backend.dto;

import com.marketplace.backend.entity.ProductImage;

public record ProductImageResponse(
        Long id,
        String filePath,
        Integer displayOrder
) {
    public static ProductImageResponse from(ProductImage image) {
        return new ProductImageResponse(image.getId(), image.getFilePath(), image.getDisplayOrder());
    }
}
