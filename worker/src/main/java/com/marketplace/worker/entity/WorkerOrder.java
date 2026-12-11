package com.marketplace.worker.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class WorkerOrder {

    @Id
    private Long id;

    @Column(name = "checkout_id", nullable = false)
    private Long checkoutId;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 35)
    private String status;

    @Column(name = "stock_deducted", nullable = false)
    private boolean stockDeducted;

    @Column(name = "stock_restored", nullable = false)
    private boolean stockRestored;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER)
    private List<WorkerOrderItem> items = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public Long getCheckoutId() {
        return checkoutId;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isStockDeducted() {
        return stockDeducted;
    }

    public boolean isStockRestored() {
        return stockRestored;
    }

    public void setStockRestored(boolean stockRestored) {
        this.stockRestored = stockRestored;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<WorkerOrderItem> getItems() {
        return items;
    }
}
