package com.inventory.orderservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "order_items")
@EntityListeners(AuditingEntityListener.class)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Order is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @NotNull(message = "Product ID is required")
    @Column(name = "product_id", nullable = false)
    private Long productId;

    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    @Column(name = "product_name", nullable = false)
    private String productName;

    @Size(max = 50, message = "SKU must not exceed 50 characters")
    @Column(name = "sku")
    private String sku;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Column(name = "description")
    private String description;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @NotNull(message = "Unit price is required")
    @Column(name = "unit_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Column(name = "discount_amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "total_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal totalPrice;

    @Column(name = "weight_kg", precision = 8, scale = 3)
    private BigDecimal weightKg;

    @Column(name = "dimensions_cm")
    private String dimensionsCm;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderItemStatus status = OrderItemStatus.PENDING;

    @Column(name = "allocated_quantity")
    private Integer allocatedQuantity = 0;

    @Column(name = "shipped_quantity")
    private Integer shippedQuantity = 0;

    @Column(name = "backorder_quantity")
    private Integer backorderQuantity = 0;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_gift")
    private Boolean isGift = false;

    @Column(name = "gift_message")
    private String giftMessage;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public OrderItem() {}

    public OrderItem(Order order, Long productId, String productName, Integer quantity, BigDecimal unitPrice) {
        this.order = order;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        updateTotalPrice();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        updateTotalPrice();
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        updateTotalPrice();
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
        updateDiscountAmount();
        updateTotalPrice();
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
        updateTotalPrice();
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
        updateTotalPrice();
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public String getDimensionsCm() {
        return dimensionsCm;
    }

    public void setDimensionsCm(String dimensionsCm) {
        this.dimensionsCm = dimensionsCm;
    }

    public OrderItemStatus getStatus() {
        return status;
    }

    public void setStatus(OrderItemStatus status) {
        this.status = status;
    }

    public Integer getAllocatedQuantity() {
        return allocatedQuantity;
    }

    public void setAllocatedQuantity(Integer allocatedQuantity) {
        this.allocatedQuantity = allocatedQuantity;
    }

    public Integer getShippedQuantity() {
        return shippedQuantity;
    }

    public void setShippedQuantity(Integer shippedQuantity) {
        this.shippedQuantity = shippedQuantity;
    }

    public Integer getBackorderQuantity() {
        return backorderQuantity;
    }

    public void setBackorderQuantity(Integer backorderQuantity) {
        this.backorderQuantity = backorderQuantity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Boolean getIsGift() {
        return isGift;
    }

    public void setIsGift(Boolean isGift) {
        this.isGift = isGift;
    }

    public String getGiftMessage() {
        return giftMessage;
    }

    public void setGiftMessage(String giftMessage) {
        this.giftMessage = giftMessage;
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
    public boolean isPending() {
        return OrderItemStatus.PENDING.equals(status);
    }

    public boolean isAllocated() {
        return OrderItemStatus.ALLOCATED.equals(status);
    }

    public boolean isShipped() {
        return OrderItemStatus.SHIPPED.equals(status);
    }

    public boolean isDelivered() {
        return OrderItemStatus.DELIVERED.equals(status);
    }

    public boolean isCancelled() {
        return OrderItemStatus.CANCELLED.equals(status);
    }

    public boolean isBackordered() {
        return OrderItemStatus.BACKORDERED.equals(status);
    }

    public boolean isPartiallyShipped() {
        return shippedQuantity > 0 && shippedQuantity < quantity;
    }

    public boolean isFullyShipped() {
        return shippedQuantity >= quantity;
    }

    public boolean isFullyAllocated() {
        return allocatedQuantity >= quantity;
    }

    public boolean isPartiallyAllocated() {
        return allocatedQuantity > 0 && allocatedQuantity < quantity;
    }

    public boolean hasBackorder() {
        return backorderQuantity > 0;
    }

    public Integer getRemainingQuantity() {
        return quantity - shippedQuantity;
    }

    public Integer getUnallocatedQuantity() {
        return quantity - allocatedQuantity;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getNetPrice() {
        return getSubtotal().subtract(discountAmount);
    }

    private void updateDiscountAmount() {
        if (discountPercentage != null && discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
            this.discountAmount = getSubtotal().multiply(discountPercentage).divide(BigDecimal.valueOf(100));
        } else {
            this.discountAmount = BigDecimal.ZERO;
        }
    }

    private void updateTotalPrice() {
        this.totalPrice = getSubtotal()
                .subtract(discountAmount)
                .add(taxAmount);
    }

    public void allocate(Integer amount) {
        if (amount > getUnallocatedQuantity()) {
            throw new IllegalArgumentException("Cannot allocate more than unallocated quantity");
        }
        this.allocatedQuantity += amount;
        if (allocatedQuantity >= quantity) {
            this.status = OrderItemStatus.ALLOCATED;
        }
    }

    public void ship(Integer amount) {
        if (amount > getRemainingQuantity()) {
            throw new IllegalArgumentException("Cannot ship more than remaining quantity");
        }
        this.shippedQuantity += amount;
        if (shippedQuantity >= quantity) {
            this.status = OrderItemStatus.SHIPPED;
        } else if (shippedQuantity > 0) {
            this.status = OrderItemStatus.PARTIALLY_SHIPPED;
        }
    }

    public void backorder(Integer amount) {
        this.backorderQuantity += amount;
        this.status = OrderItemStatus.BACKORDERED;
    }

    public void cancel() {
        this.status = OrderItemStatus.CANCELLED;
    }

    public void deliver() {
        this.status = OrderItemStatus.DELIVERED;
    }

    public BigDecimal getTotalWeight() {
        if (weightKg != null) {
            return weightKg.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return Objects.equals(id, orderItem.id) && Objects.equals(productId, orderItem.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId);
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                ", status=" + status +
                '}';
    }

    // Builder pattern
    public static class Builder {
        private Order order;
        private Long productId;
        private String productName;
        private String sku;
        private String description;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal discountPercentage;
        private BigDecimal taxAmount = BigDecimal.ZERO;
        private BigDecimal weightKg;
        private String dimensionsCm;
        private OrderItemStatus status = OrderItemStatus.PENDING;
        private String notes;
        private Boolean isGift = false;
        private String giftMessage;

        public Builder order(Order order) {
            this.order = order;
            return this;
        }

        public Builder productId(Long productId) {
            this.productId = productId;
            return this;
        }

        public Builder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public Builder sku(String sku) {
            this.sku = sku;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder unitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
            return this;
        }

        public Builder discountPercentage(BigDecimal discountPercentage) {
            this.discountPercentage = discountPercentage;
            return this;
        }

        public Builder taxAmount(BigDecimal taxAmount) {
            this.taxAmount = taxAmount;
            return this;
        }

        public Builder weightKg(BigDecimal weightKg) {
            this.weightKg = weightKg;
            return this;
        }

        public Builder dimensionsCm(String dimensionsCm) {
            this.dimensionsCm = dimensionsCm;
            return this;
        }

        public Builder status(OrderItemStatus status) {
            this.status = status;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Builder isGift(Boolean isGift) {
            this.isGift = isGift;
            return this;
        }

        public Builder giftMessage(String giftMessage) {
            this.giftMessage = giftMessage;
            return this;
        }

        public OrderItem build() {
            return new OrderItem(order, productId, productName, quantity, unitPrice);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
} 