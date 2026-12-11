package com.marketplace.worker.repository;

import com.marketplace.worker.entity.WorkerProduct;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WorkerProductRepository extends JpaRepository<WorkerProduct, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM WorkerProduct p WHERE p.id = :id")
    Optional<WorkerProduct> findByIdForUpdate(@Param("id") Long id);
}
