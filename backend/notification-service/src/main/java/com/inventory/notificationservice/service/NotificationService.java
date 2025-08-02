package com.inventory.notificationservice.service;

import com.inventory.notificationservice.entity.Notification;
import com.inventory.notificationservice.entity.NotificationStatus;
import com.inventory.notificationservice.entity.NotificationType;
import com.inventory.notificationservice.entity.NotificationChannel;
import com.inventory.notificationservice.entity.NotificationPriority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.math.BigDecimal;

/**
 * Service interface for Notification management operations.
 * Provides business logic for notification processing, delivery, and lifecycle management.
 */
public interface NotificationService {

    // Basic CRUD Operations
    Notification createNotification(Notification notification);
    Notification updateNotification(Long notificationId, Notification notification);
    void deleteNotification(Long notificationId);
    Optional<Notification> getNotificationById(Long notificationId);
    List<Notification> getAllNotifications();
    Page<Notification> getAllNotifications(Pageable pageable);

    // Notification Status Management
    void updateNotificationStatus(Long notificationId, NotificationStatus status);
    void markAsRead(Long notificationId);
    void markAsUnread(Long notificationId);
    void markAsDelivered(Long notificationId);
    void markAsFailed(Long notificationId, String failureReason);
    void markAsPending(Long notificationId);
    void markAsCancelled(Long notificationId, String cancellationReason);
    void markAsExpired(Long notificationId);

    // Notification Type Operations
    List<Notification> getNotificationsByType(NotificationType type);
    Page<Notification> getNotificationsByType(NotificationType type, Pageable pageable);
    void changeNotificationType(Long notificationId, NotificationType newType);
    List<Notification> getSystemNotifications();
    List<Notification> getUserNotifications();
    List<Notification> getOrderNotifications();
    List<Notification> getInventoryNotifications();
    List<Notification> getProductNotifications();
    List<Notification> getSecurityNotifications();

    // Channel-based Operations
    List<Notification> getNotificationsByChannel(NotificationChannel channel);
    Page<Notification> getNotificationsByChannel(NotificationChannel channel, Pageable pageable);
    void changeNotificationChannel(Long notificationId, NotificationChannel newChannel);
    List<Notification> getEmailNotifications();
    List<Notification> getSmsNotifications();
    List<Notification> getPushNotifications();
    List<Notification> getInAppNotifications();
    List<Notification> getWebhookNotifications();

    // Priority-based Operations
    List<Notification> getNotificationsByPriority(NotificationPriority priority);
    Page<Notification> getNotificationsByPriority(NotificationPriority priority, Pageable pageable);
    void changeNotificationPriority(Long notificationId, NotificationPriority newPriority);
    List<Notification> getHighPriorityNotifications();
    List<Notification> getMediumPriorityNotifications();
    List<Notification> getLowPriorityNotifications();
    List<Notification> getUrgentNotifications();

    // Recipient-based Operations
    List<Notification> getNotificationsByRecipient(Long recipientId);
    Page<Notification> getNotificationsByRecipient(Long recipientId, Pageable pageable);
    List<Notification> getNotificationsByRecipientEmail(String recipientEmail);
    List<Notification> getNotificationsByRecipientPhone(String recipientPhone);
    List<Notification> getUnreadNotificationsByRecipient(Long recipientId);
    List<Notification> getReadNotificationsByRecipient(Long recipientId);
    int getUnreadNotificationCount(Long recipientId);
    void markAllAsReadByRecipient(Long recipientId);
    void deleteAllNotificationsByRecipient(Long recipientId);

    // Date-based Operations
    List<Notification> getNotificationsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    Page<Notification> getNotificationsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<Notification> getNotificationsByDate(LocalDateTime date);
    List<Notification> getNotificationsByMonth(int year, int month);
    List<Notification> getNotificationsByYear(int year);
    List<Notification> getRecentNotifications(int days);
    List<Notification> getTodayNotifications();
    List<Notification> getYesterdayNotifications();
    List<Notification> getThisWeekNotifications();
    List<Notification> getThisMonthNotifications();

    // Search and Filter Operations
    List<Notification> searchNotificationsBySubject(String subject);
    List<Notification> searchNotificationsByContent(String content);
    List<Notification> searchNotificationsByRecipientName(String recipientName);
    Page<Notification> searchNotifications(String searchTerm, Pageable pageable);
    Page<Notification> searchNotificationsAdvanced(Long recipientId, NotificationType type, 
                                                 NotificationStatus status, NotificationChannel channel,
                                                 NotificationPriority priority, LocalDateTime startDate, 
                                                 LocalDateTime endDate, Pageable pageable);

    // Template-based Operations
    Notification createNotificationFromTemplate(Long templateId, Long recipientId, Map<String, Object> parameters);
    List<Notification> createBulkNotificationsFromTemplate(Long templateId, List<Long> recipientIds, Map<String, Object> parameters);
    void updateNotificationTemplate(Long notificationId, Long templateId);
    List<Notification> getNotificationsByTemplate(Long templateId);
    List<Object> getTemplateUsageStatistics(Long templateId);

    // Delivery Operations
    void sendNotification(Long notificationId);
    void sendBulkNotifications(List<Long> notificationIds);
    void retryFailedNotification(Long notificationId);
    void retryAllFailedNotifications();
    void cancelPendingNotification(Long notificationId);
    void cancelAllPendingNotifications();
    void scheduleNotification(Long notificationId, LocalDateTime scheduledTime);
    void rescheduleNotification(Long notificationId, LocalDateTime newScheduledTime);
    List<Notification> getScheduledNotifications();
    List<Notification> getOverdueNotifications();

    // Channel-specific Operations
    void sendEmailNotification(Long notificationId);
    void sendSmsNotification(Long notificationId);
    void sendPushNotification(Long notificationId);
    void sendInAppNotification(Long notificationId);
    void sendWebhookNotification(Long notificationId);
    boolean isEmailServiceAvailable();
    boolean isSmsServiceAvailable();
    boolean isPushServiceAvailable();
    boolean isWebhookServiceAvailable();

    // Bulk Operations
    List<Notification> createNotifications(List<Notification> notifications);
    void deleteNotifications(List<Long> notificationIds);
    void updateNotificationStatuses(List<Long> notificationIds, NotificationStatus status);
    void markNotificationsAsRead(List<Long> notificationIds);
    void markNotificationsAsUnread(List<Long> notificationIds);
    void changeNotificationTypes(List<Long> notificationIds, NotificationType newType);
    void changeNotificationChannels(List<Long> notificationIds, NotificationChannel newChannel);
    void changeNotificationPriorities(List<Long> notificationIds, NotificationPriority newPriority);

    // Analytics and Statistics Operations
    long getTotalNotificationCount();
    long getNotificationsByStatusCount(NotificationStatus status);
    long getNotificationsByTypeCount(NotificationType type);
    long getNotificationsByChannelCount(NotificationChannel channel);
    long getNotificationsByPriorityCount(NotificationPriority priority);
    long getUnreadNotificationCount();
    long getFailedNotificationCount();
    long getDeliveredNotificationCount();
    List<Object> getNotificationDeliveryStats(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getNotificationStatusDistribution();
    List<Object> getNotificationTypeDistribution();
    List<Object> getNotificationChannelDistribution();
    List<Object> getNotificationPriorityDistribution();
    List<Object> getNotificationPerformanceStats(LocalDateTime startDate, LocalDateTime endDate);

    // Business Logic Operations
    boolean isNotificationValid(Notification notification);
    boolean canNotificationBeCancelled(Long notificationId);
    boolean canNotificationBeRescheduled(Long notificationId);
    boolean canNotificationBeRetried(Long notificationId);
    void validateNotificationData(Notification notification);
    void checkNotificationPermissions(Long notificationId, String operation);
    boolean canUserAccessNotification(Long notificationId, String resourceType, Long resourceId);

    // Notification Processing Operations
    void processNotificationQueue();
    void processScheduledNotifications();
    void processFailedNotifications();
    void validateNotificationTemplate(Long templateId);
    void checkNotificationConstraints(Long notificationId);
    void applyNotificationRules(Long notificationId);
    void calculateNotificationPriority(Long notificationId);

    // Audit and History Operations
    void logNotificationActivity(Long notificationId, String action, String details, String userId);
    List<Object> getNotificationAuditLogs(Long notificationId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getNotificationChangeHistory(Long notificationId);
    List<Object> getNotificationStatusHistory(Long notificationId);
    List<Object> getNotificationDeliveryHistory(Long notificationId);

    // Performance and Optimization Operations
    List<Notification> getRecentlyCreatedNotifications(int limit);
    List<Notification> getHighPriorityPendingNotifications();
    List<Notification> getNotificationsNeedingAttention();
    List<Notification> getStuckNotifications(int hoursThreshold);
    List<Notification> getNotificationsWithIssues();
    void optimizeNotificationProcessing();
    void cleanupExpiredNotifications();
    void cleanupOldNotifications(int daysThreshold);

    // Import/Export Operations
    List<Notification> importNotificationsFromCsv(String csvContent);
    String exportNotificationsToCsv(List<Long> notificationIds);
    List<Notification> importNotificationsFromJson(String jsonContent);
    String exportNotificationsToJson(List<Long> notificationIds);
    String exportNotificationReport(Long recipientId, LocalDateTime startDate, LocalDateTime endDate);

    // Integration Operations
    void sendOrderConfirmationNotification(Long orderId);
    void sendOrderStatusUpdateNotification(Long orderId, String newStatus);
    void sendInventoryLowStockNotification(Long productId, int currentStock);
    void sendInventoryOutOfStockNotification(Long productId);
    void sendProductPriceChangeNotification(Long productId, BigDecimal oldPrice, BigDecimal newPrice);
    void sendUserAccountNotification(Long userId, String notificationType);
    void sendSecurityAlertNotification(Long userId, String alertType);
    void sendSystemMaintenanceNotification(String maintenanceDetails);
    void sendBulkSystemNotification(String message, List<Long> recipientIds);

    // Data Validation Operations
    boolean isValidRecipientEmail(String email);
    boolean isValidRecipientPhone(String phone);
    boolean isValidNotificationSubject(String subject);
    boolean isValidNotificationContent(String content);
    void validateRecipientEmail(String email);
    void validateRecipientPhone(String phone);
    void validateNotificationSubject(String subject);
    void validateNotificationContent(String content);

    // Health Check Operations
    boolean isServiceHealthy();
    long getDatabaseConnectionCount();
    double getAverageResponseTime();
    List<String> getServiceStatus();
    long getNotificationQueueSize();
    double getNotificationDeliveryRate();
    boolean isNotificationDataConsistent();
    List<String> getNotificationDataIssues();
    boolean areNotificationsBalanced();
    List<String> getNotificationBalanceIssues();
    boolean isEmailServiceHealthy();
    boolean isSmsServiceHealthy();
    boolean isPushServiceHealthy();
    boolean isWebhookServiceHealthy();
} 