package com.marketplace.backend.repository;

import com.marketplace.backend.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Long> {
    boolean existsByOrderId(Long orderId);
    List<Refund> findByPaymentIdOrderByCreatedAtAsc(Long paymentId);
}
