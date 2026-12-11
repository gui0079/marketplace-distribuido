package com.marketplace.backend.repository;

import com.marketplace.backend.entity.Checkout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckoutRepository extends JpaRepository<Checkout, Long> {
    List<Checkout> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
}
