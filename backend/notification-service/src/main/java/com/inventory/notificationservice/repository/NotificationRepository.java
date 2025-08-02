package com.inventory.notificationservice.repository;

import com.inventory.notificationservice.entity.Notification;
import com.inventory.notificationservice.entity.NotificationChannel;
import com.inventory.notificationservice.entity.NotificationPriority;
import com.inventory.notificationservice.entity.NotificationStatus;
import com.inventory.notificationservice.entity.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Basic CRUD Operations
    Optional<Notification> findByNotificationId(String notificationId);
    boolean existsByNotificationId(String notificationId);

    // Status-based Queries
    List<Notification> findByStatus(NotificationStatus status);
    Page<Notification> findByStatus(NotificationStatus status, Pageable pageable);
    List<Notification> findByStatusIn(List<NotificationStatus> statuses);
    Page<Notification> findByStatusIn(List<NotificationStatus> statuses, Pageable pageable);

    // Type-based Queries
    List<Notification> findByNotificationType(NotificationType notificationType);
    Page<Notification> findByNotificationType(NotificationType notificationType, Pageable pageable);
    List<Notification> findByNotificationTypeIn(List<NotificationType> notificationTypes);

    // Channel-based Queries
    List<Notification> findByChannel(NotificationChannel channel);
    Page<Notification> findByChannel(NotificationChannel channel, Pageable pageable);
    List<Notification> findByChannelIn(List<NotificationChannel> channels);

    // Priority-based Queries
    List<Notification> findByPriority(NotificationPriority priority);
    Page<Notification> findByPriority(NotificationPriority priority, Pageable pageable);
    List<Notification> findByPriorityGreaterThanEqual(NotificationPriority priority);

    // Recipient-based Queries
    List<Notification> findByRecipientId(Long recipientId);
    Page<Notification> findByRecipientId(Long recipientId, Pageable pageable);
    List<Notification> findByRecipientIdAndStatus(Long recipientId, NotificationStatus status);
    List<Notification> findByRecipientIdAndNotificationType(Long recipientId, NotificationType notificationType);

    // Email-based Queries
    List<Notification> findByRecipientEmail(String recipientEmail);
    Page<Notification> findByRecipientEmail(String recipientEmail, Pageable pageable);
    List<Notification> findByRecipientEmailAndStatus(String recipientEmail, NotificationStatus status);

    // Template-based Queries
    List<Notification> findByTemplateId(Long templateId);
    Page<Notification> findByTemplateId(Long templateId, Pageable pageable);
    List<Notification> findByTemplateIdAndStatus(Long templateId, NotificationStatus status);

    // Date Range Queries
    List<Notification> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    Page<Notification> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<Notification> findByCreatedAtAfter(LocalDateTime date);
    List<Notification> findByCreatedAtBefore(LocalDateTime date);

    // Scheduled Queries
    List<Notification> findByScheduledAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<Notification> findByScheduledAtBefore(LocalDateTime date);
    List<Notification> findByScheduledAtAfter(LocalDateTime date);

    // Sent/Delivered Queries
    List<Notification> findBySentAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<Notification> findByDeliveredAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<Notification> findByReadAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Advanced Search Queries
    @Query("SELECT n FROM Notification n WHERE " +
           "(:recipientId IS NULL OR n.recipientId = :recipientId) AND " +
           "(:recipientEmail IS NULL OR n.recipientEmail LIKE %:recipientEmail%) AND " +
           "(:notificationType IS NULL OR n.notificationType = :notificationType) AND " +
           "(:channel IS NULL OR n.channel = :channel) AND " +
           "(:status IS NULL OR n.status = :status) AND " +
           "(:priority IS NULL OR n.priority = :priority) AND " +
           "(:templateId IS NULL OR n.templateId = :templateId)")
    Page<Notification> findNotificationsByCriteria(
            @Param("recipientId") Long recipientId,
            @Param("recipientEmail") String recipientEmail,
            @Param("notificationType") NotificationType notificationType,
            @Param("channel") NotificationChannel channel,
            @Param("status") NotificationStatus status,
            @Param("priority") NotificationPriority priority,
            @Param("templateId") Long templateId,
            Pageable pageable);

    // Statistics Queries
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.status = :status")
    long countByStatus(@Param("status") NotificationStatus status);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.recipientId = :recipientId")
    long countByRecipientId(@Param("recipientId") Long recipientId);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.notificationType = :notificationType")
    long countByNotificationType(@Param("notificationType") NotificationType notificationType);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.channel = :channel")
    long countByChannel(@Param("channel") NotificationChannel channel);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.createdAt BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Performance Queries
    @Query("SELECT n FROM Notification n WHERE n.status = 'PENDING' AND n.scheduledAt <= :now ORDER BY n.priority DESC, n.scheduledAt ASC")
    List<Notification> findPendingNotificationsToSend(@Param("now") LocalDateTime now);

    @Query("SELECT n FROM Notification n WHERE n.status = 'SENT' AND n.deliveredAt IS NULL AND n.sentAt < :cutoffDate")
    List<Notification> findUndeliveredNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("SELECT n FROM Notification n WHERE n.status = 'DELIVERED' AND n.readAt IS NULL AND n.deliveredAt < :cutoffDate")
    List<Notification> findUnreadDeliveredNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);

    // Business Logic Queries
    @Query("SELECT n FROM Notification n WHERE n.recipientId = :recipientId AND n.status IN ('PENDING', 'SENT', 'DELIVERED') ORDER BY n.createdAt DESC")
    List<Notification> findActiveNotificationsByRecipient(@Param("recipientId") Long recipientId);

    @Query("SELECT n FROM Notification n WHERE n.notificationType = :notificationType AND n.status = 'PENDING' ORDER BY n.priority DESC, n.createdAt ASC")
    List<Notification> findPendingNotificationsByType(@Param("notificationType") NotificationType notificationType);

    @Query("SELECT n FROM Notification n WHERE n.channel = :channel AND n.status = 'PENDING' ORDER BY n.priority DESC, n.scheduledAt ASC")
    List<Notification> findPendingNotificationsByChannel(@Param("channel") NotificationChannel channel);

    // Audit Queries
    @Query("SELECT n FROM Notification n WHERE n.updatedAt BETWEEN :startDate AND :endDate ORDER BY n.updatedAt DESC")
    List<Notification> findRecentlyUpdatedNotifications(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT n FROM Notification n WHERE n.recipientId = :recipientId AND n.createdAt >= :since ORDER BY n.createdAt DESC")
    List<Notification> findRecentNotificationsByRecipient(@Param("recipientId") Long recipientId, @Param("since") LocalDateTime since);

    // Failed Notifications Queries
    @Query("SELECT n FROM Notification n WHERE n.status = 'FAILED' AND n.retryCount < :maxRetries ORDER BY n.createdAt ASC")
    List<Notification> findFailedNotificationsForRetry(@Param("maxRetries") Integer maxRetries);

    @Query("SELECT n FROM Notification n WHERE n.status = 'FAILED' AND n.retryCount >= :maxRetries ORDER BY n.createdAt DESC")
    List<Notification> findPermanentlyFailedNotifications(@Param("maxRetries") Integer maxRetries);
} 