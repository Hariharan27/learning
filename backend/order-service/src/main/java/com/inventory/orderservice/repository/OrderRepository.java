package com.inventory.orderservice.repository;

import com.inventory.orderservice.entity.Order;
import com.inventory.orderservice.entity.OrderStatus;
import com.inventory.orderservice.entity.OrderType;
import com.inventory.orderservice.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Basic CRUD Operations
    Optional<Order> findByOrderNumber(String orderNumber);
    boolean existsByOrderNumber(String orderNumber);

    // Status-based Queries
    List<Order> findByStatus(OrderStatus status);
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    List<Order> findByStatusIn(List<OrderStatus> statuses);
    Page<Order> findByStatusIn(List<OrderStatus> statuses, Pageable pageable);

    // Type-based Queries
    List<Order> findByOrderType(OrderType orderType);
    Page<Order> findByOrderType(OrderType orderType, Pageable pageable);
    List<Order> findByOrderTypeIn(List<OrderType> orderTypes);

    // Payment Status Queries
    List<Order> findByPaymentStatus(PaymentStatus paymentStatus);
    Page<Order> findByPaymentStatus(PaymentStatus paymentStatus, Pageable pageable);
    List<Order> findByPaymentStatusIn(List<PaymentStatus> paymentStatuses);

    // Customer-based Queries
    List<Order> findByCustomerEmail(String customerEmail);
    Page<Order> findByCustomerEmail(String customerEmail, Pageable pageable);
    List<Order> findByCustomerEmailAndStatus(String customerEmail, OrderStatus status);
    List<Order> findByCustomerEmailAndOrderType(String customerEmail, OrderType orderType);

    // Date Range Queries
    List<Order> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    Page<Order> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<Order> findByCreatedAtAfter(LocalDateTime date);
    List<Order> findByCreatedAtBefore(LocalDateTime date);

    // Amount-based Queries
    List<Order> findByTotalAmountGreaterThan(BigDecimal amount);
    List<Order> findByTotalAmountLessThan(BigDecimal amount);
    List<Order> findByTotalAmountBetween(BigDecimal minAmount, BigDecimal maxAmount);

    // Supplier-based Queries
    List<Order> findBySupplierId(Long supplierId);
    Page<Order> findBySupplierId(Long supplierId, Pageable pageable);
    List<Order> findBySupplierIdAndStatus(Long supplierId, OrderStatus status);

    // Advanced Search Queries
    @Query("SELECT o FROM Order o WHERE " +
           "(:orderNumber IS NULL OR o.orderNumber LIKE %:orderNumber%) AND " +
           "(:customerEmail IS NULL OR o.customerEmail LIKE %:customerEmail%) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:orderType IS NULL OR o.orderType = :orderType) AND " +
           "(:paymentStatus IS NULL OR o.paymentStatus = :paymentStatus) AND " +
           "(:supplierId IS NULL OR o.supplierId = :supplierId)")
    Page<Order> findOrdersByCriteria(
            @Param("orderNumber") String orderNumber,
            @Param("customerEmail") String customerEmail,
            @Param("status") OrderStatus status,
            @Param("orderType") OrderType orderType,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            @Param("supplierId") Long supplierId,
            Pageable pageable);

    // Statistics Queries
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    long countByStatus(@Param("status") OrderStatus status);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = :status AND o.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal sumTotalAmountByStatusAndDateRange(
            @Param("status") OrderStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // Performance Queries
    @Query("SELECT o FROM Order o WHERE o.status IN ('PENDING', 'CONFIRMED', 'PROCESSING') ORDER BY o.createdAt ASC")
    List<Order> findPendingOrdersOrderByCreatedAt();

    @Query("SELECT o FROM Order o WHERE o.paymentStatus = 'PENDING' AND o.createdAt < :cutoffDate")
    List<Order> findOverduePendingPayments(@Param("cutoffDate") LocalDateTime cutoffDate);

    // Audit Queries
    @Query("SELECT o FROM Order o WHERE o.updatedAt BETWEEN :startDate AND :endDate ORDER BY o.updatedAt DESC")
    List<Order> findRecentlyUpdatedOrders(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Business Logic Queries
    @Query("SELECT o FROM Order o WHERE o.status = 'BACKORDERED' AND o.updatedAt < :cutoffDate")
    List<Order> findStaleBackorders(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("SELECT o FROM Order o WHERE o.status = 'ON_HOLD' AND o.updatedAt < :cutoffDate")
    List<Order> findStaleOnHoldOrders(@Param("cutoffDate") LocalDateTime cutoffDate);
} 