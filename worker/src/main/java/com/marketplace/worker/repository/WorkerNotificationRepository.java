package com.marketplace.worker.repository;

import com.marketplace.worker.entity.WorkerNotification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkerNotificationRepository extends JpaRepository<WorkerNotification, Long> {
}
