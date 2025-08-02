package com.inventory.orderservice.repository;

import com.inventory.orderservice.entity.OrderItem;
import com.inventory.orderservice.entity.OrderItemStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Basic CRUD Operations
    List<OrderItem> findByOrderId(Long orderId);
    Page<OrderItem> findByOrderId(Long orderId, Pageable pageable);
    Optional<OrderItem> findByOrderIdAndProductId(Long orderId, Long productId);

    // Status-based Queries
    List<OrderItem> findByStatus(OrderItemStatus status);
    Page<OrderItem> findByStatus(OrderItemStatus status, Pageable pageable);
    List<OrderItem> findByStatusIn(List<OrderItemStatus> statuses);
    List<OrderItem> findByOrderIdAndStatus(Long orderId, OrderItemStatus status);

    // Product-based Queries
    List<OrderItem> findByProductId(Long productId);
    Page<OrderItem> findByProductId(Long productId, Pageable pageable);
    List<OrderItem> findByProductIdAndStatus(Long productId, OrderItemStatus status);

    // Quantity-based Queries
    List<OrderItem> findByQuantityGreaterThan(Integer quantity);
    List<OrderItem> findByQuantityLessThan(Integer quantity);
    List<OrderItem> findByQuantityBetween(Integer minQuantity, Integer maxQuantity);

    // Price-based Queries
    List<OrderItem> findByUnitPriceGreaterThan(BigDecimal price);
    List<OrderItem> findByUnitPriceLessThan(BigDecimal price);
    List<OrderItem> findByUnitPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    List<OrderItem> findByTotalPriceGreaterThan(BigDecimal totalPrice);

    // Allocation and Shipping Queries
    List<OrderItem> findByIsAllocatedTrue();
    List<OrderItem> findByIsAllocatedFalse();
    List<OrderItem> findByIsShippedTrue();
    List<OrderItem> findByIsShippedFalse();
    List<OrderItem> findByOrderIdAndIsAllocated(Long orderId, Boolean isAllocated);
    List<OrderItem> findByOrderIdAndIsShipped(Long orderId, Boolean isShipped);

    // Advanced Search Queries
    @Query("SELECT oi FROM OrderItem oi WHERE " +
           "(:orderId IS NULL OR oi.order.id = :orderId) AND " +
           "(:productId IS NULL OR oi.productId = :productId) AND " +
           "(:status IS NULL OR oi.status = :status) AND " +
           "(:isAllocated IS NULL OR oi.isAllocated = :isAllocated) AND " +
           "(:isShipped IS NULL OR oi.isShipped = :isShipped)")
    Page<OrderItem> findOrderItemsByCriteria(
            @Param("orderId") Long orderId,
            @Param("productId") Long productId,
            @Param("status") OrderItemStatus status,
            @Param("isAllocated") Boolean isAllocated,
            @Param("isShipped") Boolean isShipped,
            Pageable pageable);

    // Statistics Queries
    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.status = :status")
    long countByStatus(@Param("status") OrderItemStatus status);

    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.order.id = :orderId")
    long countByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT SUM(oi.totalPrice) FROM OrderItem oi WHERE oi.order.id = :orderId")
    BigDecimal sumTotalPriceByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi WHERE oi.productId = :productId AND oi.status = :status")
    Integer sumQuantityByProductIdAndStatus(@Param("productId") Long productId, @Param("status") OrderItemStatus status);

    // Performance Queries
    @Query("SELECT oi FROM OrderItem oi WHERE oi.status IN ('PENDING', 'ALLOCATED') AND oi.isAllocated = false ORDER BY oi.createdAt ASC")
    List<OrderItem> findPendingAllocationOrderItems();

    @Query("SELECT oi FROM OrderItem oi WHERE oi.status = 'BACKORDERED' ORDER BY oi.createdAt ASC")
    List<OrderItem> findBackorderedItems();

    @Query("SELECT oi FROM OrderItem oi WHERE oi.status = 'ALLOCATED' AND oi.isShipped = false ORDER BY oi.allocatedAt ASC")
    List<OrderItem> findAllocatedButNotShippedItems();

    // Business Logic Queries
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId AND oi.status NOT IN ('CANCELLED', 'REFUNDED')")
    List<OrderItem> findActiveOrderItemsByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.productId = :productId AND oi.status IN ('PENDING', 'ALLOCATED', 'PARTIALLY_SHIPPED')")
    List<OrderItem> findActiveOrderItemsByProductId(@Param("productId") Long productId);

    // Audit Queries
    @Query("SELECT oi FROM OrderItem oi WHERE oi.updatedAt BETWEEN :startDate AND :endDate ORDER BY oi.updatedAt DESC")
    List<OrderItem> findRecentlyUpdatedOrderItems(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate);

    // Inventory Integration Queries
    @Query("SELECT oi FROM OrderItem oi WHERE oi.status = 'PENDING' AND oi.quantity > :minQuantity ORDER BY oi.createdAt ASC")
    List<OrderItem> findHighQuantityPendingItems(@Param("minQuantity") Integer minQuantity);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.status = 'ALLOCATED' AND oi.allocatedAt < :cutoffDate")
    List<OrderItem> findStaleAllocatedItems(@Param("cutoffDate") java.time.LocalDateTime cutoffDate);
} 