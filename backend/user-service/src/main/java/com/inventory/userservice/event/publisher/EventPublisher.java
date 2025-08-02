package com.inventory.userservice.event.publisher;

import com.inventory.userservice.event.dto.EventDTO;
import com.inventory.userservice.event.dto.UserEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.util.concurrent.CompletableFuture;

/**
 * Event Publisher for publishing events to Kafka topics.
 * Provides comprehensive event publishing functionality with error handling and monitoring.
 */
@Component
public class EventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(EventPublisher.class);

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private KafkaTemplate<String, Object> deadLetterKafkaTemplate;

    /**
     * Publish event to Kafka topic
     */
    public CompletableFuture<SendResult<String, Object>> publishEvent(String topic, EventDTO event) {
        return publishEvent(topic, event.getEventId(), event);
    }

    /**
     * Publish event to Kafka topic with custom key
     */
    public CompletableFuture<SendResult<String, Object>> publishEvent(String topic, String key, EventDTO event) {
        logger.info("Publishing event to topic {}: {}", topic, event.getEventSummary());
        
        ListenableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, event);
        
        CompletableFuture<SendResult<String, Object>> completableFuture = new CompletableFuture<>();
        
        future.addCallback(new ListenableFutureCallback<SendResult<String, Object>>() {
            @Override
            public void onSuccess(SendResult<String, Object> result) {
                logger.info("Event published successfully to topic {}: partition={}, offset={}", 
                    topic, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                completableFuture.complete(result);
            }

            @Override
            public void onFailure(Throwable ex) {
                logger.error("Failed to publish event to topic {}: {}", topic, ex.getMessage(), ex);
                completableFuture.completeException(ex);
                
                // Send to dead letter queue
                sendToDeadLetterQueue(topic, key, event, ex.getMessage());
            }
        });
        
        return completableFuture;
    }

    /**
     * Publish user created event
     */
    public CompletableFuture<SendResult<String, Object>> publishUserCreated(UserEventDTO event) {
        return publishEvent("user.created", event.getUserId().toString(), event);
    }

    /**
     * Publish user updated event
     */
    public CompletableFuture<SendResult<String, Object>> publishUserUpdated(UserEventDTO event) {
        return publishEvent("user.updated", event.getUserId().toString(), event);
    }

    /**
     * Publish user deleted event
     */
    public CompletableFuture<SendResult<String, Object>> publishUserDeleted(UserEventDTO event) {
        return publishEvent("user.deleted", event.getUserId().toString(), event);
    }

    /**
     * Publish user activated event
     */
    public CompletableFuture<SendResult<String, Object>> publishUserActivated(UserEventDTO event) {
        return publishEvent("user.activated", event.getUserId().toString(), event);
    }

    /**
     * Publish user deactivated event
     */
    public CompletableFuture<SendResult<String, Object>> publishUserDeactivated(UserEventDTO event) {
        return publishEvent("user.deactivated", event.getUserId().toString(), event);
    }

    /**
     * Publish user login event
     */
    public CompletableFuture<SendResult<String, Object>> publishUserLogin(UserEventDTO event) {
        return publishEvent("user.login", event.getUserId().toString(), event);
    }

    /**
     * Publish user logout event
     */
    public CompletableFuture<SendResult<String, Object>> publishUserLogout(UserEventDTO event) {
        return publishEvent("user.logout", event.getUserId().toString(), event);
    }

    /**
     * Publish password changed event
     */
    public CompletableFuture<SendResult<String, Object>> publishPasswordChanged(UserEventDTO event) {
        return publishEvent("user.password.changed", event.getUserId().toString(), event);
    }

    /**
     * Publish role changed event
     */
    public CompletableFuture<SendResult<String, Object>> publishRoleChanged(UserEventDTO event) {
        return publishEvent("user.role.changed", event.getUserId().toString(), event);
    }

    /**
     * Publish session expired event
     */
    public CompletableFuture<SendResult<String, Object>> publishSessionExpired(UserEventDTO event) {
        return publishEvent("user.session.expired", event.getUserId().toString(), event);
    }

    /**
     * Publish event with retry mechanism
     */
    public CompletableFuture<SendResult<String, Object>> publishEventWithRetry(String topic, EventDTO event, int maxRetries) {
        return publishEventWithRetry(topic, event.getEventId(), event, maxRetries);
    }

    /**
     * Publish event with retry mechanism and custom key
     */
    public CompletableFuture<SendResult<String, Object>> publishEventWithRetry(String topic, String key, EventDTO event, int maxRetries) {
        CompletableFuture<SendResult<String, Object>> future = new CompletableFuture<>();
        
        publishEventWithRetryInternal(topic, key, event, maxRetries, 0, future);
        
        return future;
    }

    /**
     * Internal retry mechanism
     */
    private void publishEventWithRetryInternal(String topic, String key, EventDTO event, int maxRetries, 
                                             int currentRetry, CompletableFuture<SendResult<String, Object>> future) {
        ListenableFuture<SendResult<String, Object>> kafkaFuture = kafkaTemplate.send(topic, key, event);
        
        kafkaFuture.addCallback(new ListenableFutureCallback<SendResult<String, Object>>() {
            @Override
            public void onSuccess(SendResult<String, Object> result) {
                logger.info("Event published successfully to topic {} (attempt {}/{}): partition={}, offset={}", 
                    topic, currentRetry + 1, maxRetries + 1, 
                    result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                future.complete(result);
            }

            @Override
            public void onFailure(Throwable ex) {
                logger.warn("Failed to publish event to topic {} (attempt {}/{}): {}", 
                    topic, currentRetry + 1, maxRetries + 1, ex.getMessage());
                
                if (currentRetry < maxRetries) {
                    // Retry after exponential backoff
                    long delay = (long) Math.pow(2, currentRetry) * 1000; // Exponential backoff
                    logger.info("Retrying event publication to topic {} in {} ms", topic, delay);
                    
                    try {
                        Thread.sleep(delay);
                        publishEventWithRetryInternal(topic, key, event, maxRetries, currentRetry + 1, future);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        future.completeException(e);
                    }
                } else {
                    logger.error("Failed to publish event to topic {} after {} attempts: {}", 
                        topic, maxRetries + 1, ex.getMessage(), ex);
                    future.completeException(ex);
                    
                    // Send to dead letter queue
                    sendToDeadLetterQueue(topic, key, event, ex.getMessage());
                }
            }
        });
    }

    /**
     * Send failed event to dead letter queue
     */
    private void sendToDeadLetterQueue(String originalTopic, String key, EventDTO event, String errorMessage) {
        try {
            // Add error information to event
            event.addMetadata("originalTopic", originalTopic);
            event.addMetadata("errorMessage", errorMessage);
            event.addMetadata("failedAt", java.time.LocalDateTime.now());
            
            String deadLetterTopic = originalTopic + ".dlq";
            ListenableFuture<SendResult<String, Object>> dlqFuture = deadLetterKafkaTemplate.send(deadLetterTopic, key, event);
            
            dlqFuture.addCallback(new ListenableFutureCallback<SendResult<String, Object>>() {
                @Override
                public void onSuccess(SendResult<String, Object> result) {
                    logger.info("Event sent to dead letter queue {}: partition={}, offset={}", 
                        deadLetterTopic, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                }

                @Override
                public void onFailure(Throwable ex) {
                    logger.error("Failed to send event to dead letter queue {}: {}", deadLetterTopic, ex.getMessage(), ex);
                }
            });
        } catch (Exception e) {
            logger.error("Failed to send event to dead letter queue: {}", e.getMessage(), e);
        }
    }

    /**
     * Publish batch of events
     */
    public CompletableFuture<Void> publishBatch(String topic, java.util.List<EventDTO> events) {
        CompletableFuture<Void> batchFuture = new CompletableFuture<>();
        java.util.List<CompletableFuture<SendResult<String, Object>>> futures = new java.util.ArrayList<>();
        
        for (EventDTO event : events) {
            futures.add(publishEvent(topic, event));
        }
        
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenAccept(v -> {
                logger.info("Successfully published batch of {} events to topic {}", events.size(), topic);
                batchFuture.complete(null);
            })
            .exceptionally(ex -> {
                logger.error("Failed to publish batch of {} events to topic {}: {}", 
                    events.size(), topic, ex.getMessage(), ex);
                batchFuture.completeException(ex);
                return null;
            });
        
        return batchFuture;
    }

    /**
     * Check if Kafka is available
     */
    public boolean isKafkaAvailable() {
        try {
            // Try to get metadata to check if Kafka is available
            kafkaTemplate.getDefaultTopic();
            return true;
        } catch (Exception e) {
            logger.warn("Kafka is not available: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get Kafka template statistics
     */
    public java.util.Map<String, Object> getKafkaStatistics() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("kafkaAvailable", isKafkaAvailable());
        stats.put("defaultTopic", kafkaTemplate.getDefaultTopic());
        stats.put("producerFactory", kafkaTemplate.getProducerFactory().getClass().getSimpleName());
        return stats;
    }
} 