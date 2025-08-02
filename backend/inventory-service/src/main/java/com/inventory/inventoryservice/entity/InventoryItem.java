package com.inventory.inventoryservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "inventory_items")
@EntityListeners(AuditingEntityListener.class)
public class InventoryItem {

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

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity must be non-negative")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Min(value = 0, message = "Reserved quantity must be non-negative")
    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity = 0;

    @Min(value = 0, message = "Available quantity must be non-negative")
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity = 0;

    @Column(name = "minimum_stock_level")
    private Integer minimumStockLevel;

    @Column(name = "maximum_stock_level")
    private Integer maximumStockLevel;

    @Column(name = "reorder_point")
    private Integer reorderPoint;

    @Column(name = "unit_cost", precision = 10, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "total_value", precision = 15, scale = 2)
    private BigDecimal totalValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InventoryStatus status = InventoryStatus.ACTIVE;

    @Column(name = "last_restocked_at")
    private LocalDateTime lastRestockedAt;

    @Column(name = "last_audit_at")
    private LocalDateTime lastAuditAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public InventoryItem() {}

    public InventoryItem(Long productId, Location location, Integer quantity) {
        this.productId = productId;
        this.location = location;
        this.quantity = quantity;
        this.availableQuantity = quantity;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        updateAvailableQuantity();
    }

    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
        updateAvailableQuantity();
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getMinimumStockLevel() {
        return minimumStockLevel;
    }

    public void setMinimumStockLevel(Integer minimumStockLevel) {
        this.minimumStockLevel = minimumStockLevel;
    }

    public Integer getMaximumStockLevel() {
        return maximumStockLevel;
    }

    public void setMaximumStockLevel(Integer maximumStockLevel) {
        this.maximumStockLevel = maximumStockLevel;
    }

    public Integer getReorderPoint() {
        return reorderPoint;
    }

    public void setReorderPoint(Integer reorderPoint) {
        this.reorderPoint = reorderPoint;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
        updateTotalValue();
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public InventoryStatus getStatus() {
        return status;
    }

    public void setStatus(InventoryStatus status) {
        this.status = status;
    }

    public LocalDateTime getLastRestockedAt() {
        return lastRestockedAt;
    }

    public void setLastRestockedAt(LocalDateTime lastRestockedAt) {
        this.lastRestockedAt = lastRestockedAt;
    }

    public LocalDateTime getLastAuditAt() {
        return lastAuditAt;
    }

    public void setLastAuditAt(LocalDateTime lastAuditAt) {
        this.lastAuditAt = lastAuditAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Business methods
    public boolean isInStock() {
        return availableQuantity > 0;
    }

    public boolean isOutOfStock() {
        return availableQuantity <= 0;
    }

    public boolean isLowStock() {
        return minimumStockLevel != null && availableQuantity <= minimumStockLevel;
    }

    public boolean needsReorder() {
        return reorderPoint != null && availableQuantity <= reorderPoint;
    }

    public boolean isOverstocked() {
        return maximumStockLevel != null && quantity > maximumStockLevel;
    }

    public void addStock(Integer amount) {
        this.quantity += amount;
        updateAvailableQuantity();
        this.lastRestockedAt = LocalDateTime.now();
    }

    public void removeStock(Integer amount) {
        if (amount > availableQuantity) {
            throw new IllegalArgumentException("Cannot remove more stock than available");
        }
        this.quantity -= amount;
        updateAvailableQuantity();
    }

    public void reserveStock(Integer amount) {
        if (amount > availableQuantity) {
            throw new IllegalArgumentException("Cannot reserve more stock than available");
        }
        this.reservedQuantity += amount;
        updateAvailableQuantity();
    }

    public void releaseReservedStock(Integer amount) {
        if (amount > reservedQuantity) {
            throw new IllegalArgumentException("Cannot release more reserved stock than reserved");
        }
        this.reservedQuantity -= amount;
        updateAvailableQuantity();
    }

    public void consumeReservedStock(Integer amount) {
        if (amount > reservedQuantity) {
            throw new IllegalArgumentException("Cannot consume more reserved stock than reserved");
        }
        this.reservedQuantity -= amount;
        this.quantity -= amount;
        updateAvailableQuantity();
    }

    private void updateAvailableQuantity() {
        this.availableQuantity = Math.max(0, this.quantity - this.reservedQuantity);
    }

    private void updateTotalValue() {
        if (this.unitCost != null && this.quantity != null) {
            this.totalValue = this.unitCost.multiply(BigDecimal.valueOf(this.quantity));
        }
    }

    public void updateLastAudit() {
        this.lastAuditAt = LocalDateTime.now();
    }

    public void activate() {
        this.status = InventoryStatus.ACTIVE;
    }

    public void deactivate() {
        this.status = InventoryStatus.INACTIVE;
    }

    public void quarantine() {
        this.status = InventoryStatus.QUARANTINED;
    }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InventoryItem that = (InventoryItem) o;
        return Objects.equals(id, that.id) && Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId);
    }

    @Override
    public String toString() {
        return "InventoryItem{" +
                "id=" + id +
                ", productId=" + productId +
                ", location=" + (location != null ? location.getName() : null) +
                ", quantity=" + quantity +
                ", availableQuantity=" + availableQuantity +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }

    // Builder pattern
    public static class Builder {
        private Long productId;
        private Location location;
        private Integer quantity;
        private Integer reservedQuantity = 0;
        private Integer minimumStockLevel;
        private Integer maximumStockLevel;
        private Integer reorderPoint;
        private BigDecimal unitCost;
        private InventoryStatus status = InventoryStatus.ACTIVE;
        private String notes;

        public Builder productId(Long productId) {
            this.productId = productId;
            return this;
        }

        public Builder location(Location location) {
            this.location = location;
            return this;
        }

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder reservedQuantity(Integer reservedQuantity) {
            this.reservedQuantity = reservedQuantity;
            return this;
        }

        public Builder minimumStockLevel(Integer minimumStockLevel) {
            this.minimumStockLevel = minimumStockLevel;
            return this;
        }

        public Builder maximumStockLevel(Integer maximumStockLevel) {
            this.maximumStockLevel = maximumStockLevel;
            return this;
        }

        public Builder reorderPoint(Integer reorderPoint) {
            this.reorderPoint = reorderPoint;
            return this;
        }

        public Builder unitCost(BigDecimal unitCost) {
            this.unitCost = unitCost;
            return this;
        }

        public Builder status(InventoryStatus status) {
            this.status = status;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public InventoryItem build() {
            return new InventoryItem(productId, location, quantity);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
} 