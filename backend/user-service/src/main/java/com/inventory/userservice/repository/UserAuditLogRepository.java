package com.inventory.userservice.repository;

import com.inventory.userservice.entity.UserAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserAuditLogRepository extends JpaRepository<UserAuditLog, Long> {

    // User-based queries
    List<UserAuditLog> findByUserId(Long userId);
    List<UserAuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);
    Page<UserAuditLog> findByUserId(Long userId, Pageable pageable);

    // Action-based queries
    List<UserAuditLog> findByAction(String action);
    List<UserAuditLog> findByActionAndUserId(String action, Long userId);
    long countByAction(String action);

    // Time-based queries
    List<UserAuditLog> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<UserAuditLog> findByCreatedAtAfter(LocalDateTime date);
    List<UserAuditLog> findByCreatedAtBefore(LocalDateTime date);

    // IP address queries
    List<UserAuditLog> findByIpAddress(String ipAddress);
    List<UserAuditLog> findByIpAddressAndCreatedAtBetween(String ipAddress, LocalDateTime startDate, LocalDateTime endDate);

    // Complex search queries
    @Query("SELECT ual FROM UserAuditLog ual WHERE " +
           "(:userId IS NULL OR ual.user.id = :userId) AND " +
           "(:action IS NULL OR ual.action = :action) AND " +
           "(:ipAddress IS NULL OR ual.ipAddress = :ipAddress) AND " +
           "(:startDate IS NULL OR ual.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR ual.createdAt <= :endDate)")
    Page<UserAuditLog> findAuditLogsByCriteria(
            @Param("userId") Long userId,
            @Param("action") String action,
            @Param("ipAddress") String ipAddress,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    // Statistics queries
    @Query("SELECT ual.action, COUNT(ual) FROM UserAuditLog ual GROUP BY ual.action")
    List<Object[]> countAuditLogsByAction();

    @Query("SELECT ual.user.id, COUNT(ual) FROM UserAuditLog ual GROUP BY ual.user.id ORDER BY COUNT(ual) DESC")
    List<Object[]> countAuditLogsByUser();

    @Query("SELECT COUNT(ual) FROM UserAuditLog ual WHERE ual.createdAt >= :startDate AND ual.createdAt < :endDate")
    long countAuditLogsBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Security-related queries
    @Query("SELECT ual FROM UserAuditLog ual WHERE ual.action IN ('LOGIN_FAILED', 'PASSWORD_CHANGE', 'ACCOUNT_LOCKED') " +
           "AND ual.createdAt >= :since ORDER BY ual.createdAt DESC")
    List<UserAuditLog> findSecurityEvents(@Param("since") LocalDateTime since);

    @Query("SELECT ual.ipAddress, COUNT(ual) FROM UserAuditLog ual " +
           "WHERE ual.action = 'LOGIN_FAILED' AND ual.createdAt >= :since " +
           "GROUP BY ual.ipAddress HAVING COUNT(ual) > :threshold")
    List<Object[]> findSuspiciousIPs(@Param("since") LocalDateTime since, @Param("threshold") long threshold);

    // Performance queries
    @Query("SELECT ual FROM UserAuditLog ual WHERE ual.user.id = :userId " +
           "ORDER BY ual.createdAt DESC LIMIT :limit")
    List<UserAuditLog> findRecentAuditLogsByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    // Cleanup queries
    @Query("SELECT COUNT(ual) FROM UserAuditLog ual WHERE ual.createdAt < :date")
    long countAuditLogsOlderThan(@Param("date") LocalDateTime date);

    // User activity queries
    @Query("SELECT ual.user.id, MAX(ual.createdAt) FROM UserAuditLog ual " +
           "WHERE ual.action = 'LOGIN_SUCCESS' GROUP BY ual.user.id")
    List<Object[]> findLastLoginByUser();

    @Query("SELECT ual.user.id, COUNT(ual) FROM UserAuditLog ual " +
           "WHERE ual.action = 'LOGIN_SUCCESS' AND ual.createdAt >= :since " +
           "GROUP BY ual.user.id ORDER BY COUNT(ual) DESC")
    List<Object[]> findMostActiveUsers(@Param("since") LocalDateTime since);
} 