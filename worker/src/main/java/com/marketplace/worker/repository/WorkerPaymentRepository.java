package com.marketplace.worker.repository;

import com.marketplace.worker.entity.WorkerPayment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WorkerPaymentRepository extends JpaRepository<WorkerPayment, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM WorkerPayment p WHERE p.checkoutId = :checkoutId")
    Optional<WorkerPayment> findByCheckoutIdForUpdate(@Param("checkoutId") Long checkoutId);
}
