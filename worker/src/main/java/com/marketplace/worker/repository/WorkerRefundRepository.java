package com.marketplace.worker.repository;

import com.marketplace.worker.entity.WorkerRefund;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkerRefundRepository extends JpaRepository<WorkerRefund, Long> {
    boolean existsByOrderId(Long orderId);
}
