package com.inventory.inventoryservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "inventory_transactions")
@EntityListeners(AuditingEntityListener.class)
public class InventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Product ID is required")
    @Column(name = "product_id", nullable = false)
    private Long productId;

    @NotNull(message = "Location is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @NotNull(message = "Transaction type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be positive")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_cost", precision = 10, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "total_cost", precision = 15, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "reference_id")
    private String referenceId;

    @Column(name = "reference_type")
    private String referenceType;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TransactionStatus status = TransactionStatus.COMPLETED;

    @Column(name = "previous_quantity")
    private Integer previousQuantity;

    @Column(name = "new_quantity")
    private Integer newQuantity;

    @Column(name = "previous_reserved_quantity")
    private Integer previousReservedQuantity;

    @Column(name = "new_reserved_quantity")
    private Integer newReservedQuantity;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructors
    public InventoryTransaction() {}

    public InventoryTransaction(Long productId, Location location, TransactionType transactionType, Integer quantity) {
        this.productId = productId;
        this.location = location;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.transactionDate = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
        updateTotalCost();
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public Integer getPreviousQuantity() {
        return previousQuantity;
    }

    public void setPreviousQuantity(Integer previousQuantity) {
        this.previousQuantity = previousQuantity;
    }

    public Integer getNewQuantity() {
        return newQuantity;
    }

    public void setNewQuantity(Integer newQuantity) {
        this.newQuantity = newQuantity;
    }

    public Integer getPreviousReservedQuantity() {
        return previousReservedQuantity;
    }

    public void setPreviousReservedQuantity(Integer previousReservedQuantity) {
        this.previousReservedQuantity = previousReservedQuantity;
    }

    public Integer getNewReservedQuantity() {
        return newReservedQuantity;
    }

    public void setNewReservedQuantity(Integer newReservedQuantity) {
        this.newReservedQuantity = newReservedQuantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Business methods
    public boolean isInbound() {
        return TransactionType.INBOUND.equals(transactionType) || 
               TransactionType.RETURN.equals(transactionType) ||
               TransactionType.ADJUSTMENT_INCREASE.equals(transactionType);
    }

    public boolean isOutbound() {
        return TransactionType.OUTBOUND.equals(transactionType) || 
               TransactionType.SALE.equals(transactionType) ||
               TransactionType.ADJUSTMENT_DECREASE.equals(transactionType);
    }

    public boolean isReservation() {
        return TransactionType.RESERVE.equals(transactionType) || 
               TransactionType.RELEASE_RESERVATION.equals(transactionType);
    }

    public boolean isCompleted() {
        return TransactionStatus.COMPLETED.equals(status);
    }

    public boolean isPending() {
        return TransactionStatus.PENDING.equals(status);
    }

    public boolean isCancelled() {
        return TransactionStatus.CANCELLED.equals(status);
    }

    public boolean isFailed() {
        return TransactionStatus.FAILED.equals(status);
    }

    public void complete() {
        this.status = TransactionStatus.COMPLETED;
    }

    public void cancel() {
        this.status = TransactionStatus.CANCELLED;
    }

    public void fail() {
        this.status = TransactionStatus.FAILED;
    }

    public void setPending() {
        this.status = TransactionStatus.PENDING;
    }

    public void setQuantityChange(Integer previousQuantity, Integer newQuantity) {
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
    }

    public void setReservedQuantityChange(Integer previousReservedQuantity, Integer newReservedQuantity) {
        this.previousReservedQuantity = previousReservedQuantity;
        this.newReservedQuantity = newReservedQuantity;
    }

    private void updateTotalCost() {
        if (this.unitCost != null && this.quantity != null) {
            this.totalCost = this.unitCost.multiply(BigDecimal.valueOf(this.quantity));
        }
    }

    public String getTransactionSummary() {
        return String.format("%s: %d units of product %d at location %s", 
                transactionType, quantity, productId, 
                location != null ? location.getName() : "Unknown");
    }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryTransaction that = (InventoryTransaction) o;
        return Objects.equals(id, that.id) && Objects.equals(transactionDate, that.transactionDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, transactionDate);
    }

    @Override
    public String toString() {
        return "InventoryTransaction{" +
                "id=" + id +
                ", productId=" + productId +
                ", location=" + (location != null ? location.getName() : null) +
                ", transactionType=" + transactionType +
                ", quantity=" + quantity +
                ", status=" + status +
                ", transactionDate=" + transactionDate +
                '}';
    }

    // Builder pattern
    public static class Builder {
        private Long productId;
        private Location location;
        private TransactionType transactionType;
        private Integer quantity;
        private BigDecimal unitCost;
        private String referenceId;
        private String referenceType;
        private Long userId;
        private String notes;
        private LocalDateTime transactionDate;
        private TransactionStatus status = TransactionStatus.COMPLETED;
        private Integer previousQuantity;
        private Integer newQuantity;
        private Integer previousReservedQuantity;
        private Integer newReservedQuantity;

        public Builder productId(Long productId) {
            this.productId = productId;
            return this;
        }

        public Builder location(Location location) {
            this.location = location;
            return this;
        }

        public Builder transactionType(TransactionType transactionType) {
            this.transactionType = transactionType;
            return this;
        }

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder unitCost(BigDecimal unitCost) {
            this.unitCost = unitCost;
            return this;
        }

        public Builder referenceId(String referenceId) {
            this.referenceId = referenceId;
            return this;
        }

        public Builder referenceType(String referenceType) {
            this.referenceType = referenceType;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Builder transactionDate(LocalDateTime transactionDate) {
            this.transactionDate = transactionDate;
            return this;
        }

        public Builder status(TransactionStatus status) {
            this.status = status;
            return this;
        }

        public Builder previousQuantity(Integer previousQuantity) {
            this.previousQuantity = previousQuantity;
            return this;
        }

        public Builder newQuantity(Integer newQuantity) {
            this.newQuantity = newQuantity;
            return this;
        }

        public Builder previousReservedQuantity(Integer previousReservedQuantity) {
            this.previousReservedQuantity = previousReservedQuantity;
            return this;
        }

        public Builder newReservedQuantity(Integer newReservedQuantity) {
            this.newReservedQuantity = newReservedQuantity;
            return this;
        }

        public InventoryTransaction build() {
            return new InventoryTransaction(productId, location, transactionType, quantity);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
} 