package com.inventory.analyticsservice.repository;

import com.inventory.analyticsservice.entity.AnalyticsEvent;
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
public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, Long> {

    // Basic CRUD Operations
    Optional<AnalyticsEvent> findByEventId(String eventId);
    boolean existsByEventId(String eventId);

    // Event Type Queries
    List<AnalyticsEvent> findByEventType(String eventType);
    Page<AnalyticsEvent> findByEventType(String eventType, Pageable pageable);
    List<AnalyticsEvent> findByEventTypeIn(List<String> eventTypes);

    // Entity-based Queries
    List<AnalyticsEvent> findByEntityType(String entityType);
    Page<AnalyticsEvent> findByEntityType(String entityType, Pageable pageable);
    List<AnalyticsEvent> findByEntityTypeIn(List<String> entityTypes);

    // Entity ID Queries
    List<AnalyticsEvent> findByEntityId(Long entityId);
    Page<AnalyticsEvent> findByEntityId(Long entityId, Pageable pageable);
    List<AnalyticsEvent> findByEntityIdAndEntityType(Long entityId, String entityType);

    // User-based Queries
    List<AnalyticsEvent> findByUserId(Long userId);
    Page<AnalyticsEvent> findByUserId(Long userId, Pageable pageable);
    List<AnalyticsEvent> findByUserIdAndEventType(Long userId, String eventType);

    // Session-based Queries
    List<AnalyticsEvent> findBySessionId(String sessionId);
    Page<AnalyticsEvent> findBySessionId(String sessionId, Pageable pageable);
    List<AnalyticsEvent> findBySessionIdAndEventType(String sessionId, String eventType);

    // IP Address Queries
    List<AnalyticsEvent> findByIpAddress(String ipAddress);
    List<AnalyticsEvent> findByIpAddressAndEventType(String ipAddress, String eventType);

    // User Agent Queries
    List<AnalyticsEvent> findByUserAgent(String userAgent);
    List<AnalyticsEvent> findByUserAgentContaining(String userAgent);

    // Date Range Queries
    List<AnalyticsEvent> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);
    Page<AnalyticsEvent> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<AnalyticsEvent> findByTimestampAfter(LocalDateTime date);
    List<AnalyticsEvent> findByTimestampBefore(LocalDateTime date);

    // Value-based Queries
    List<AnalyticsEvent> findByNumericValueGreaterThan(BigDecimal value);
    List<AnalyticsEvent> findByNumericValueLessThan(BigDecimal value);
    List<AnalyticsEvent> findByNumericValueBetween(BigDecimal minValue, BigDecimal maxValue);

    // Source-based Queries
    List<AnalyticsEvent> findBySource(String source);
    Page<AnalyticsEvent> findBySource(String source, Pageable pageable);
    List<AnalyticsEvent> findBySourceIn(List<String> sources);

    // Priority-based Queries
    List<AnalyticsEvent> findByPriority(String priority);
    List<AnalyticsEvent> findByPriorityGreaterThanEqual(String priority);

    // Advanced Search Queries
    @Query("SELECT ae FROM AnalyticsEvent ae WHERE " +
           "(:eventType IS NULL OR ae.eventType = :eventType) AND " +
           "(:entityType IS NULL OR ae.entityType = :entityType) AND " +
           "(:entityId IS NULL OR ae.entityId = :entityId) AND " +
           "(:userId IS NULL OR ae.userId = :userId) AND " +
           "(:sessionId IS NULL OR ae.sessionId = :sessionId) AND " +
           "(:source IS NULL OR ae.source = :source) AND " +
           "(:priority IS NULL OR ae.priority = :priority)")
    Page<AnalyticsEvent> findEventsByCriteria(
            @Param("eventType") String eventType,
            @Param("entityType") String entityType,
            @Param("entityId") Long entityId,
            @Param("userId") Long userId,
            @Param("sessionId") String sessionId,
            @Param("source") String source,
            @Param("priority") String priority,
            Pageable pageable);

    // Statistics Queries
    @Query("SELECT COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventType = :eventType")
    long countByEventType(@Param("eventType") String eventType);

    @Query("SELECT COUNT(ae) FROM AnalyticsEvent ae WHERE ae.entityType = :entityType")
    long countByEntityType(@Param("entityType") String entityType);

    @Query("SELECT COUNT(ae) FROM AnalyticsEvent ae WHERE ae.userId = :userId")
    long countByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(ae) FROM AnalyticsEvent ae WHERE ae.timestamp BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(ae) FROM AnalyticsEvent ae WHERE ae.eventType = :eventType AND ae.timestamp BETWEEN :startDate AND :endDate")
    long countByEventTypeAndDateRange(@Param("eventType") String eventType, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Performance Queries
    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.timestamp >= :since ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findRecentEvents(@Param("since") LocalDateTime since);

    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.eventType = :eventType ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findRecentEventsByType(@Param("eventType") String eventType);

    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.userId = :userId ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findRecentEventsByUser(@Param("userId") Long userId);

    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.entityId = :entityId AND ae.entityType = :entityType ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findRecentEventsByEntity(@Param("entityId") Long entityId, @Param("entityType") String entityType);

    // Business Logic Queries
    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.eventType IN ('USER_LOGIN', 'USER_LOGOUT', 'USER_REGISTER') ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findUserAuthenticationEvents();

    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.eventType IN ('PRODUCT_VIEW', 'PRODUCT_PURCHASE', 'PRODUCT_REVIEW') ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findProductInteractionEvents();

    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.eventType IN ('ORDER_CREATED', 'ORDER_COMPLETED', 'ORDER_CANCELLED') ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findOrderLifecycleEvents();

    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.eventType IN ('INVENTORY_LOW', 'INVENTORY_OUT', 'INVENTORY_RESTOCKED') ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findInventoryEvents();

    // Audit Queries
    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.timestamp BETWEEN :startDate AND :endDate ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findEventsInTimeRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.updatedAt BETWEEN :startDate AND :endDate ORDER BY ae.updatedAt DESC")
    List<AnalyticsEvent> findRecentlyUpdatedEvents(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Analytics Queries
    @Query("SELECT ae.eventType, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.timestamp BETWEEN :startDate AND :endDate GROUP BY ae.eventType")
    List<Object[]> countEventsByTypeInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT ae.entityType, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.timestamp BETWEEN :startDate AND :endDate GROUP BY ae.entityType")
    List<Object[]> countEventsByEntityTypeInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT ae.userId, COUNT(ae) FROM AnalyticsEvent ae WHERE ae.timestamp BETWEEN :startDate AND :endDate GROUP BY ae.userId ORDER BY COUNT(ae) DESC")
    List<Object[]> countEventsByUserInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Security Queries
    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.ipAddress = :ipAddress AND ae.timestamp >= :since ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findRecentActivityByIp(@Param("ipAddress") String ipAddress, @Param("since") LocalDateTime since);

    @Query("SELECT ae FROM AnalyticsEvent ae WHERE ae.eventType = 'SECURITY_ALERT' ORDER BY ae.timestamp DESC")
    List<AnalyticsEvent> findSecurityAlerts();
} 