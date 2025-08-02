package com.inventory.userservice.event.handler;

import com.inventory.userservice.event.dto.EventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Event Handler for processing events from other services.
 * Provides comprehensive event handling functionality with error handling and monitoring.
 */
@Component
public class EventHandler {

    private static final Logger logger = LoggerFactory.getLogger(EventHandler.class);

    /**
     * Handle product created events
     */
    @KafkaListener(topics = "product.created", groupId = "user-service-group")
    public void handleProductCreated(@Payload EventDTO event, 
                                   @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                   @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                   @Header(KafkaHeaders.OFFSET) long offset,
                                   Acknowledgment acknowledgment) {
        try {
            logger.info("Received product created event: {} from topic: {}, partition: {}, offset: {}", 
                event.getEventSummary(), topic, partition, offset);
            
            // Process product created event
            processProductCreatedEvent(event);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed product created event: {}", event.getEventId());
        } catch (Exception e) {
            logger.error("Failed to process product created event: {}", e.getMessage(), e);
            // Don't acknowledge - let Kafka retry
        }
    }

    /**
     * Handle product updated events
     */
    @KafkaListener(topics = "product.updated", groupId = "user-service-group")
    public void handleProductUpdated(@Payload EventDTO event, 
                                   @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                   @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                   @Header(KafkaHeaders.OFFSET) long offset,
                                   Acknowledgment acknowledgment) {
        try {
            logger.info("Received product updated event: {} from topic: {}, partition: {}, offset: {}", 
                event.getEventSummary(), topic, partition, offset);
            
            // Process product updated event
            processProductUpdatedEvent(event);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed product updated event: {}", event.getEventId());
        } catch (Exception e) {
            logger.error("Failed to process product updated event: {}", e.getMessage(), e);
            // Don't acknowledge - let Kafka retry
        }
    }

    /**
     * Handle inventory updated events
     */
    @KafkaListener(topics = "inventory.updated", groupId = "user-service-group")
    public void handleInventoryUpdated(@Payload EventDTO event, 
                                     @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                     @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                     @Header(KafkaHeaders.OFFSET) long offset,
                                     Acknowledgment acknowledgment) {
        try {
            logger.info("Received inventory updated event: {} from topic: {}, partition: {}, offset: {}", 
                event.getEventSummary(), topic, partition, offset);
            
            // Process inventory updated event
            processInventoryUpdatedEvent(event);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed inventory updated event: {}", event.getEventId());
        } catch (Exception e) {
            logger.error("Failed to process inventory updated event: {}", e.getMessage(), e);
            // Don't acknowledge - let Kafka retry
        }
    }

    /**
     * Handle order created events
     */
    @KafkaListener(topics = "order.created", groupId = "user-service-group")
    public void handleOrderCreated(@Payload EventDTO event, 
                                 @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                 @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                 @Header(KafkaHeaders.OFFSET) long offset,
                                 Acknowledgment acknowledgment) {
        try {
            logger.info("Received order created event: {} from topic: {}, partition: {}, offset: {}", 
                event.getEventSummary(), topic, partition, offset);
            
            // Process order created event
            processOrderCreatedEvent(event);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed order created event: {}", event.getEventId());
        } catch (Exception e) {
            logger.error("Failed to process order created event: {}", e.getMessage(), e);
            // Don't acknowledge - let Kafka retry
        }
    }

    /**
     * Handle order updated events
     */
    @KafkaListener(topics = "order.updated", groupId = "user-service-group")
    public void handleOrderUpdated(@Payload EventDTO event, 
                                 @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                 @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                 @Header(KafkaHeaders.OFFSET) long offset,
                                 Acknowledgment acknowledgment) {
        try {
            logger.info("Received order updated event: {} from topic: {}, partition: {}, offset: {}", 
                event.getEventSummary(), topic, partition, offset);
            
            // Process order updated event
            processOrderUpdatedEvent(event);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed order updated event: {}", event.getEventId());
        } catch (Exception e) {
            logger.error("Failed to process order updated event: {}", e.getMessage(), e);
            // Don't acknowledge - let Kafka retry
        }
    }

    /**
     * Handle notification sent events
     */
    @KafkaListener(topics = "notification.sent", groupId = "user-service-group")
    public void handleNotificationSent(@Payload EventDTO event, 
                                     @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                     @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
                                     @Header(KafkaHeaders.OFFSET) long offset,
                                     Acknowledgment acknowledgment) {
        try {
            logger.info("Received notification sent event: {} from topic: {}, partition: {}, offset: {}", 
                event.getEventSummary(), topic, partition, offset);
            
            // Process notification sent event
            processNotificationSentEvent(event);
            
            // Acknowledge the message
            acknowledgment.acknowledge();
            
            logger.info("Successfully processed notification sent event: {}", event.getEventId());
        } catch (Exception e) {
            logger.error("Failed to process notification sent event: {}", e.getMessage(), e);
            // Don't acknowledge - let Kafka retry
        }
    }

    /**
     * Process product created event
     */
    private void processProductCreatedEvent(EventDTO event) {
        try {
            // Extract product information from event
            Map<String, Object> productData = (Map<String, Object>) event.getMetadataValue("productData");
            if (productData != null) {
                Long productId = (Long) productData.get("productId");
                String productName = (String) productData.get("productName");
                String createdBy = (String) productData.get("createdBy");
                
                logger.info("Processing product created event - Product ID: {}, Name: {}, Created By: {}", 
                    productId, productName, createdBy);
                
                // TODO: Implement business logic for product created event
                // For example:
                // - Update user statistics
                // - Send notifications to relevant users
                // - Update user preferences
                // - Log activity for audit purposes
            }
        } catch (Exception e) {
            logger.error("Error processing product created event: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Process product updated event
     */
    private void processProductUpdatedEvent(EventDTO event) {
        try {
            // Extract product information from event
            Map<String, Object> productData = (Map<String, Object>) event.getMetadataValue("productData");
            Map<String, Object> changes = (Map<String, Object>) event.getMetadataValue("changes");
            
            if (productData != null) {
                Long productId = (Long) productData.get("productId");
                String productName = (String) productData.get("productName");
                String updatedBy = (String) productData.get("updatedBy");
                
                logger.info("Processing product updated event - Product ID: {}, Name: {}, Updated By: {}, Changes: {}", 
                    productId, productName, updatedBy, changes);
                
                // TODO: Implement business logic for product updated event
                // For example:
                // - Update user preferences if product details changed
                // - Send notifications to users who have this product in their favorites
                // - Update user activity logs
            }
        } catch (Exception e) {
            logger.error("Error processing product updated event: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Process inventory updated event
     */
    private void processInventoryUpdatedEvent(EventDTO event) {
        try {
            // Extract inventory information from event
            Map<String, Object> inventoryData = (Map<String, Object>) event.getMetadataValue("inventoryData");
            
            if (inventoryData != null) {
                Long productId = (Long) inventoryData.get("productId");
                Integer currentStock = (Integer) inventoryData.get("currentStock");
                Integer previousStock = (Integer) inventoryData.get("previousStock");
                String action = (String) inventoryData.get("action");
                
                logger.info("Processing inventory updated event - Product ID: {}, Current Stock: {}, Previous Stock: {}, Action: {}", 
                    productId, currentStock, previousStock, action);
                
                // TODO: Implement business logic for inventory updated event
                // For example:
                // - Check if stock is low and notify relevant users
                // - Update user preferences if product is out of stock
                // - Send notifications to users who have this product in their wishlist
            }
        } catch (Exception e) {
            logger.error("Error processing inventory updated event: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Process order created event
     */
    private void processOrderCreatedEvent(EventDTO event) {
        try {
            // Extract order information from event
            Map<String, Object> orderData = (Map<String, Object>) event.getMetadataValue("orderData");
            
            if (orderData != null) {
                Long orderId = (Long) orderData.get("orderId");
                Long customerId = (Long) orderData.get("customerId");
                String orderNumber = (String) orderData.get("orderNumber");
                Double totalAmount = (Double) orderData.get("totalAmount");
                
                logger.info("Processing order created event - Order ID: {}, Customer ID: {}, Order Number: {}, Total Amount: {}", 
                    orderId, customerId, orderNumber, totalAmount);
                
                // TODO: Implement business logic for order created event
                // For example:
                // - Update user order history
                // - Update user statistics
                // - Send order confirmation notifications
                // - Update user preferences based on order
            }
        } catch (Exception e) {
            logger.error("Error processing order created event: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Process order updated event
     */
    private void processOrderUpdatedEvent(EventDTO event) {
        try {
            // Extract order information from event
            Map<String, Object> orderData = (Map<String, Object>) event.getMetadataValue("orderData");
            Map<String, Object> changes = (Map<String, Object>) event.getMetadataValue("changes");
            
            if (orderData != null) {
                Long orderId = (Long) orderData.get("orderId");
                Long customerId = (Long) orderData.get("customerId");
                String orderStatus = (String) orderData.get("orderStatus");
                
                logger.info("Processing order updated event - Order ID: {}, Customer ID: {}, Status: {}, Changes: {}", 
                    orderId, customerId, orderStatus, changes);
                
                // TODO: Implement business logic for order updated event
                // For example:
                // - Update user order history
                // - Send status update notifications
                // - Update user preferences based on order status
            }
        } catch (Exception e) {
            logger.error("Error processing order updated event: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Process notification sent event
     */
    private void processNotificationSentEvent(EventDTO event) {
        try {
            // Extract notification information from event
            Map<String, Object> notificationData = (Map<String, Object>) event.getMetadataValue("notificationData");
            
            if (notificationData != null) {
                Long notificationId = (Long) notificationData.get("notificationId");
                Long recipientId = (Long) notificationData.get("recipientId");
                String notificationType = (String) notificationData.get("notificationType");
                String status = (String) notificationData.get("status");
                
                logger.info("Processing notification sent event - Notification ID: {}, Recipient ID: {}, Type: {}, Status: {}", 
                    notificationId, recipientId, notificationType, status);
                
                // TODO: Implement business logic for notification sent event
                // For example:
                // - Update user notification preferences
                // - Log notification activity
                // - Update user statistics
            }
        } catch (Exception e) {
            logger.error("Error processing notification sent event: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Get event handler statistics
     */
    public Map<String, Object> getEventHandlerStatistics() {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("handlerName", "UserServiceEventHandler");
        stats.put("topicsSubscribed", new String[]{
            "product.created", "product.updated", "inventory.updated", 
            "order.created", "order.updated", "notification.sent"
        });
        stats.put("groupId", "user-service-group");
        return stats;
    }
} 