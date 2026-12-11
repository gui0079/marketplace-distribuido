package com.marketplace.backend.repository;

import com.marketplace.backend.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    long countByFilePath(String filePath);
}
