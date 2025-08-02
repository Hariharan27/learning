package com.inventory.notificationservice.controller;

import com.inventory.notificationservice.entity.Notification;
import com.inventory.notificationservice.entity.NotificationStatus;
import com.inventory.notificationservice.entity.NotificationType;
import com.inventory.notificationservice.entity.NotificationChannel;
import com.inventory.notificationservice.entity.NotificationPriority;
import com.inventory.notificationservice.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for Notification management operations.
 * Provides endpoints for notification CRUD operations, delivery, and lifecycle management.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // Basic CRUD Operations

    /**
     * Create a new notification
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('USER')")
    public ResponseEntity<Map<String, Object>> createNotification(@RequestBody Notification notification) {
        try {
            Notification createdNotification = notificationService.createNotification(notification);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification created successfully");
            response.put("data", createdNotification);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get notification by ID
     */
    @GetMapping("/{notificationId}")
    public ResponseEntity<Map<String, Object>> getNotificationById(@PathVariable Long notificationId) {
        try {
            Optional<Notification> notification = notificationService.getNotificationById(notificationId);
            Map<String, Object> response = new HashMap<>();
            if (notification.isPresent()) {
                response.put("success", true);
                response.put("data", notification.get());
            } else {
                response.put("success", false);
                response.put("message", "Notification not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update notification
     */
    @PutMapping("/{notificationId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateNotification(@PathVariable Long notificationId, @RequestBody Notification notification) {
        try {
            Notification updatedNotification = notificationService.updateNotification(notificationId, notification);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification updated successfully");
            response.put("data", updatedNotification);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Delete notification
     */
    @DeleteMapping("/{notificationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteNotification(@PathVariable Long notificationId) {
        try {
            notificationService.deleteNotification(notificationId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all notifications with pagination
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Notification> notifications = notificationService.getAllNotifications(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications.getContent());
            response.put("pagination", Map.of(
                "currentPage", notifications.getNumber(),
                "totalPages", notifications.getTotalPages(),
                "totalElements", notifications.getTotalElements(),
                "size", notifications.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Notification Status Management

    /**
     * Update notification status
     */
    @PutMapping("/{notificationId}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateNotificationStatus(
            @PathVariable Long notificationId, 
            @RequestBody Map<String, String> statusRequest) {
        try {
            String status = statusRequest.get("status");
            NotificationStatus notificationStatus = NotificationStatus.valueOf(status.toUpperCase());
            notificationService.updateNotificationStatus(notificationId, notificationStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification status updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update notification status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Mark notification as read
     */
    @PutMapping("/{notificationId}/mark-read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Long notificationId) {
        try {
            notificationService.markAsRead(notificationId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification marked as read successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to mark notification as read: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Mark notification as unread
     */
    @PutMapping("/{notificationId}/mark-unread")
    public ResponseEntity<Map<String, Object>> markAsUnread(@PathVariable Long notificationId) {
        try {
            notificationService.markAsUnread(notificationId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification marked as unread successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to mark notification as unread: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Mark notification as delivered
     */
    @PutMapping("/{notificationId}/mark-delivered")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> markAsDelivered(@PathVariable Long notificationId) {
        try {
            notificationService.markAsDelivered(notificationId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification marked as delivered successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to mark notification as delivered: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Recipient-based Operations

    /**
     * Get notifications by recipient
     */
    @GetMapping("/recipient/{recipientId}")
    public ResponseEntity<Map<String, Object>> getNotificationsByRecipient(
            @PathVariable Long recipientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Notification> notifications = notificationService.getNotificationsByRecipient(recipientId, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications.getContent());
            response.put("pagination", Map.of(
                "currentPage", notifications.getNumber(),
                "totalPages", notifications.getTotalPages(),
                "totalElements", notifications.getTotalElements(),
                "size", notifications.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notifications by recipient: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get unread notifications by recipient
     */
    @GetMapping("/recipient/{recipientId}/unread")
    public ResponseEntity<Map<String, Object>> getUnreadNotificationsByRecipient(@PathVariable Long recipientId) {
        try {
            List<Notification> notifications = notificationService.getUnreadNotificationsByRecipient(recipientId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get unread notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get unread notification count by recipient
     */
    @GetMapping("/recipient/{recipientId}/unread-count")
    public ResponseEntity<Map<String, Object>> getUnreadNotificationCount(@PathVariable Long recipientId) {
        try {
            int count = notificationService.getUnreadNotificationCount(recipientId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Map.of("recipientId", recipientId, "unreadCount", count));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get unread notification count: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Mark all notifications as read by recipient
     */
    @PutMapping("/recipient/{recipientId}/mark-all-read")
    public ResponseEntity<Map<String, Object>> markAllAsReadByRecipient(@PathVariable Long recipientId) {
        try {
            notificationService.markAllAsReadByRecipient(recipientId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "All notifications marked as read successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to mark all notifications as read: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Type-based Operations

    /**
     * Get notifications by type
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<Map<String, Object>> getNotificationsByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            NotificationType notificationType = NotificationType.valueOf(type.toUpperCase());
            Pageable pageable = PageRequest.of(page, size);
            Page<Notification> notifications = notificationService.getNotificationsByType(notificationType, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications.getContent());
            response.put("pagination", Map.of(
                "currentPage", notifications.getNumber(),
                "totalPages", notifications.getTotalPages(),
                "totalElements", notifications.getTotalElements(),
                "size", notifications.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notifications by type: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get system notifications
     */
    @GetMapping("/system")
    public ResponseEntity<Map<String, Object>> getSystemNotifications() {
        try {
            List<Notification> notifications = notificationService.getSystemNotifications();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get system notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Channel-based Operations

    /**
     * Get notifications by channel
     */
    @GetMapping("/channel/{channel}")
    public ResponseEntity<Map<String, Object>> getNotificationsByChannel(
            @PathVariable String channel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            NotificationChannel notificationChannel = NotificationChannel.valueOf(channel.toUpperCase());
            Pageable pageable = PageRequest.of(page, size);
            Page<Notification> notifications = notificationService.getNotificationsByChannel(notificationChannel, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications.getContent());
            response.put("pagination", Map.of(
                "currentPage", notifications.getNumber(),
                "totalPages", notifications.getTotalPages(),
                "totalElements", notifications.getTotalElements(),
                "size", notifications.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get notifications by channel: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get email notifications
     */
    @GetMapping("/email")
    public ResponseEntity<Map<String, Object>> getEmailNotifications() {
        try {
            List<Notification> notifications = notificationService.getEmailNotifications();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get email notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Priority-based Operations

    /**
     * Get high priority notifications
     */
    @GetMapping("/priority/high")
    public ResponseEntity<Map<String, Object>> getHighPriorityNotifications() {
        try {
            List<Notification> notifications = notificationService.getHighPriorityNotifications();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get high priority notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get urgent notifications
     */
    @GetMapping("/priority/urgent")
    public ResponseEntity<Map<String, Object>> getUrgentNotifications() {
        try {
            List<Notification> notifications = notificationService.getUrgentNotifications();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get urgent notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Delivery Operations

    /**
     * Send notification
     */
    @PostMapping("/{notificationId}/send")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> sendNotification(@PathVariable Long notificationId) {
        try {
            notificationService.sendNotification(notificationId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification sent successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to send notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Retry failed notification
     */
    @PostMapping("/{notificationId}/retry")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> retryFailedNotification(@PathVariable Long notificationId) {
        try {
            notificationService.retryFailedNotification(notificationId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Notification retry initiated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to retry notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Retry all failed notifications
     */
    @PostMapping("/retry-all-failed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> retryAllFailedNotifications() {
        try {
            notificationService.retryAllFailedNotifications();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "All failed notifications retry initiated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to retry all failed notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Integration Operations

    /**
     * Send order confirmation notification
     */
    @PostMapping("/order/{orderId}/confirmation")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> sendOrderConfirmationNotification(@PathVariable Long orderId) {
        try {
            notificationService.sendOrderConfirmationNotification(orderId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order confirmation notification sent successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to send order confirmation notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Send inventory low stock notification
     */
    @PostMapping("/inventory/{productId}/low-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> sendInventoryLowStockNotification(
            @PathVariable Long productId,
            @RequestBody Map<String, Integer> stockRequest) {
        try {
            int currentStock = stockRequest.get("currentStock");
            notificationService.sendInventoryLowStockNotification(productId, currentStock);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Low stock notification sent successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to send low stock notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Send system maintenance notification
     */
    @PostMapping("/system/maintenance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> sendSystemMaintenanceNotification(
            @RequestBody Map<String, String> maintenanceRequest) {
        try {
            String maintenanceDetails = maintenanceRequest.get("maintenanceDetails");
            notificationService.sendSystemMaintenanceNotification(maintenanceDetails);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "System maintenance notification sent successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to send system maintenance notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Statistics Operations

    /**
     * Get notification statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getNotificationStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalNotifications", notificationService.getTotalNotificationCount());
            statistics.put("unreadNotifications", notificationService.getUnreadNotificationCount());
            statistics.put("failedNotifications", notificationService.getFailedNotificationCount());
            statistics.put("deliveredNotifications", notificationService.getDeliveredNotificationCount());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", statistics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Search Operations

    /**
     * Search notifications
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchNotifications(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Notification> notifications = notificationService.searchNotifications(searchTerm, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", notifications.getContent());
            response.put("pagination", Map.of(
                "currentPage", notifications.getNumber(),
                "totalPages", notifications.getTotalPages(),
                "totalElements", notifications.getTotalElements(),
                "size", notifications.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to search notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Health Check

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        try {
            Map<String, Object> health = new HashMap<>();
            health.put("status", notificationService.isServiceHealthy() ? "HEALTHY" : "UNHEALTHY");
            health.put("serviceStatus", notificationService.getServiceStatus());
            health.put("dataConsistent", notificationService.isNotificationDataConsistent());
            health.put("dataIssues", notificationService.getNotificationDataIssues());
            health.put("notificationsBalanced", notificationService.areNotificationsBalanced());
            health.put("notificationBalanceIssues", notificationService.getNotificationBalanceIssues());
            health.put("emailServiceHealthy", notificationService.isEmailServiceHealthy());
            health.put("smsServiceHealthy", notificationService.isSmsServiceHealthy());
            health.put("pushServiceHealthy", notificationService.isPushServiceHealthy());
            health.put("webhookServiceHealthy", notificationService.isWebhookServiceHealthy());
            health.put("timestamp", LocalDateTime.now());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", health);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Health check failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }
    }
} 