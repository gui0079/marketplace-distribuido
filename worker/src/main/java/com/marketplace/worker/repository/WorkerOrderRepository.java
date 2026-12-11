package com.marketplace.worker.repository;

import com.marketplace.worker.entity.WorkerOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WorkerOrderRepository extends JpaRepository<WorkerOrder, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM WorkerOrder o WHERE o.id = :id")
    Optional<WorkerOrder> findByIdForUpdate(@Param("id") Long id);
}
