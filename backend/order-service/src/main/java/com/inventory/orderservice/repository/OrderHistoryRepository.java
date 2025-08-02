package com.inventory.orderservice.repository;

import com.inventory.orderservice.entity.OrderHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, Long> {

    // Basic CRUD Operations
    List<OrderHistory> findByOrderId(Long orderId);
    Page<OrderHistory> findByOrderId(Long orderId, Pageable pageable);
    List<OrderHistory> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    // Action-based Queries
    List<OrderHistory> findByAction(String action);
    Page<OrderHistory> findByAction(String action, Pageable pageable);
    List<OrderHistory> findByActionIn(List<String> actions);
    List<OrderHistory> findByOrderIdAndAction(Long orderId, String action);

    // Status-based Queries
    List<OrderHistory> findByPreviousStatus(String previousStatus);
    List<OrderHistory> findByNewStatus(String newStatus);
    List<OrderHistory> findByPreviousStatusAndNewStatus(String previousStatus, String newStatus);
    List<OrderHistory> findByOrderIdAndNewStatus(Long orderId, String newStatus);

    // User-based Queries
    List<OrderHistory> findByUserId(Long userId);
    Page<OrderHistory> findByUserId(Long userId, Pageable pageable);
    List<OrderHistory> findByUserIdAndOrderId(Long userId, Long orderId);
    List<OrderHistory> findByUserIdAndAction(Long userId, String action);

    // Date Range Queries
    List<OrderHistory> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    Page<OrderHistory> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<OrderHistory> findByCreatedAtAfter(LocalDateTime date);
    List<OrderHistory> findByCreatedAtBefore(LocalDateTime date);
    List<OrderHistory> findByOrderIdAndCreatedAtBetween(Long orderId, LocalDateTime startDate, LocalDateTime endDate);

    // IP Address Queries
    List<OrderHistory> findByIpAddress(String ipAddress);
    List<OrderHistory> findByOrderIdAndIpAddress(Long orderId, String ipAddress);

    // Advanced Search Queries
    @Query("SELECT oh FROM OrderHistory oh WHERE " +
           "(:orderId IS NULL OR oh.order.id = :orderId) AND " +
           "(:action IS NULL OR oh.action = :action) AND " +
           "(:userId IS NULL OR oh.userId = :userId) AND " +
           "(:previousStatus IS NULL OR oh.previousStatus = :previousStatus) AND " +
           "(:newStatus IS NULL OR oh.newStatus = :newStatus)")
    Page<OrderHistory> findOrderHistoryByCriteria(
            @Param("orderId") Long orderId,
            @Param("action") String action,
            @Param("userId") Long userId,
            @Param("previousStatus") String previousStatus,
            @Param("newStatus") String newStatus,
            Pageable pageable);

    // Statistics Queries
    @Query("SELECT COUNT(oh) FROM OrderHistory oh WHERE oh.order.id = :orderId")
    long countByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT COUNT(oh) FROM OrderHistory oh WHERE oh.action = :action")
    long countByAction(@Param("action") String action);

    @Query("SELECT COUNT(oh) FROM OrderHistory oh WHERE oh.userId = :userId")
    long countByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(oh) FROM OrderHistory oh WHERE oh.createdAt BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Performance Queries
    @Query("SELECT oh FROM OrderHistory oh WHERE oh.order.id = :orderId ORDER BY oh.createdAt DESC")
    List<OrderHistory> findLatestOrderHistoryByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT oh FROM OrderHistory oh WHERE oh.action = 'STATUS_CHANGED' ORDER BY oh.createdAt DESC")
    List<OrderHistory> findRecentStatusChanges();

    @Query("SELECT oh FROM OrderHistory oh WHERE oh.userId = :userId ORDER BY oh.createdAt DESC")
    List<OrderHistory> findRecentUserActions(@Param("userId") Long userId);

    // Audit Queries
    @Query("SELECT oh FROM OrderHistory oh WHERE oh.createdAt BETWEEN :startDate AND :endDate ORDER BY oh.createdAt DESC")
    List<OrderHistory> findRecentOrderHistory(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT oh FROM OrderHistory oh WHERE oh.order.id = :orderId AND oh.createdAt >= :since ORDER BY oh.createdAt DESC")
    List<OrderHistory> findOrderHistorySince(@Param("orderId") Long orderId, @Param("since") LocalDateTime since);

    // Business Logic Queries
    @Query("SELECT oh FROM OrderHistory oh WHERE oh.action = 'STATUS_CHANGED' AND oh.newStatus = :status ORDER BY oh.createdAt DESC")
    List<OrderHistory> findStatusChangeTo(@Param("status") String status);

    @Query("SELECT oh FROM OrderHistory oh WHERE oh.action = 'STATUS_CHANGED' AND oh.previousStatus = :status ORDER BY oh.createdAt DESC")
    List<OrderHistory> findStatusChangeFrom(@Param("status") String status);

    @Query("SELECT oh FROM OrderHistory oh WHERE oh.order.id = :orderId AND oh.action IN ('CREATED', 'STATUS_CHANGED', 'CANCELLED', 'COMPLETED') ORDER BY oh.createdAt DESC")
    List<OrderHistory> findKeyOrderEvents(@Param("orderId") Long orderId);

    // Security Queries
    @Query("SELECT oh FROM OrderHistory oh WHERE oh.ipAddress = :ipAddress AND oh.createdAt >= :since ORDER BY oh.createdAt DESC")
    List<OrderHistory> findRecentActivityByIp(@Param("ipAddress") String ipAddress, @Param("since") LocalDateTime since);

    @Query("SELECT oh FROM OrderHistory oh WHERE oh.userId = :userId AND oh.action = 'LOGIN' ORDER BY oh.createdAt DESC")
    List<OrderHistory> findUserLoginHistory(@Param("userId") Long userId);
} 