package com.inventory.analyticsservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "analytics_events")
@EntityListeners(AuditingEntityListener.class)
public class AnalyticsEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Event type is required")
    @Size(max = 100, message = "Event type must not exceed 100 characters")
    @Column(name = "event_type", nullable = false)
    private String eventType;

    @NotBlank(message = "Event name is required")
    @Size(max = 200, message = "Event name must not exceed 200 characters")
    @Column(name = "event_name", nullable = false)
    private String eventName;

    @NotNull(message = "Event timestamp is required")
    @Column(name = "event_timestamp", nullable = false)
    private LocalDateTime eventTimestamp;

    @Column(name = "user_id")
    private Long userId;

    @Size(max = 100, message = "User name must not exceed 100 characters")
    @Column(name = "user_name")
    private String userName;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "referrer")
    private String referrer;

    @Column(name = "source_service")
    private String sourceService;

    @Column(name = "entity_type")
    private String entityType;

    @Column(name = "entity_id")
    private String entityId;

    @Column(name = "category")
    private String category;

    @Column(name = "subcategory")
    private String subcategory;

    @Column(name = "action")
    private String action;

    @Column(name = "value", precision = 15, scale = 2)
    private BigDecimal value;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "currency", length = 3)
    private String currency = "USD";

    @Column(name = "location")
    private String location;

    @Column(name = "device_type")
    private String deviceType;

    @Column(name = "browser")
    private String browser;

    @Column(name = "operating_system")
    private String operatingSystem;

    @Column(name = "properties", columnDefinition = "JSONB")
    private String properties;

    @Column(name = "metadata", columnDefinition = "JSONB")
    private String metadata;

    @Column(name = "tags")
    private String tags;

    @Column(name = "is_processed")
    private Boolean isProcessed = false;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructors
    public AnalyticsEvent() {}

    public AnalyticsEvent(String eventType, String eventName, LocalDateTime eventTimestamp) {
        this.eventType = eventType;
        this.eventName = eventName;
        this.eventTimestamp = eventTimestamp;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public LocalDateTime getEventTimestamp() {
        return eventTimestamp;
    }

    public void setEventTimestamp(LocalDateTime eventTimestamp) {
        this.eventTimestamp = eventTimestamp;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getReferrer() {
        return referrer;
    }

    public void setReferrer(String referrer) {
        this.referrer = referrer;
    }

    public String getSourceService() {
        return sourceService;
    }

    public void setSourceService(String sourceService) {
        this.sourceService = sourceService;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubcategory() {
        return subcategory;
    }

    public void setSubcategory(String subcategory) {
        this.subcategory = subcategory;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public void setOperatingSystem(String operatingSystem) {
        this.operatingSystem = operatingSystem;
    }

    public String getProperties() {
        return properties;
    }

    public void setProperties(String properties) {
        this.properties = properties;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Boolean getIsProcessed() {
        return isProcessed;
    }

    public void setIsProcessed(Boolean isProcessed) {
        this.isProcessed = isProcessed;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Business methods
    public boolean isProcessed() {
        return isProcessed;
    }

    public boolean isUnprocessed() {
        return !isProcessed;
    }

    public boolean hasError() {
        return errorMessage != null && !errorMessage.isEmpty();
    }

    public boolean isUserEvent() {
        return userId != null;
    }

    public boolean isSystemEvent() {
        return userId == null;
    }

    public boolean isOrderEvent() {
        return "ORDER".equals(entityType);
    }

    public boolean isProductEvent() {
        return "PRODUCT".equals(entityType);
    }

    public boolean isInventoryEvent() {
        return "INVENTORY".equals(entityType);
    }

    public boolean isUserEntityEvent() {
        return "USER".equals(entityType);
    }

    public boolean isPaymentEvent() {
        return "PAYMENT".equals(entityType);
    }

    public boolean isMonetaryEvent() {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isQuantityEvent() {
        return quantity != null && quantity > 0;
    }

    public void markAsProcessed() {
        this.isProcessed = true;
        this.processedAt = LocalDateTime.now();
    }

    public void markAsError(String errorMessage) {
        this.errorMessage = errorMessage;
        this.isProcessed = false;
    }

    public String getEventKey() {
        return eventType + ":" + eventName + ":" + entityType + ":" + entityId;
    }

    public String getFullEventName() {
        StringBuilder fullName = new StringBuilder(eventName);
        if (category != null && !category.isEmpty()) {
            fullName.append(" - ").append(category);
        }
        if (subcategory != null && !subcategory.isEmpty()) {
            fullName.append(" - ").append(subcategory);
        }
        if (action != null && !action.isEmpty()) {
            fullName.append(" - ").append(action);
        }
        return fullName.toString();
    }

    public boolean isRecent() {
        return eventTimestamp.isAfter(LocalDateTime.now().minusDays(7));
    }

    public boolean isToday() {
        return eventTimestamp.toLocalDate().equals(LocalDateTime.now().toLocalDate());
    }

    public boolean isThisWeek() {
        LocalDateTime weekAgo = LocalDateTime.now().minusWeeks(1);
        return eventTimestamp.isAfter(weekAgo);
    }

    public boolean isThisMonth() {
        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);
        return eventTimestamp.isAfter(monthAgo);
    }

    public boolean isThisYear() {
        LocalDateTime yearAgo = LocalDateTime.now().minusYears(1);
        return eventTimestamp.isAfter(yearAgo);
    }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AnalyticsEvent that = (AnalyticsEvent) o;
        return Objects.equals(id, that.id) && Objects.equals(eventTimestamp, that.eventTimestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, eventTimestamp);
    }

    @Override
    public String toString() {
        return "AnalyticsEvent{" +
                "id=" + id +
                ", eventType='" + eventType + '\'' +
                ", eventName='" + eventName + '\'' +
                ", eventTimestamp=" + eventTimestamp +
                ", userId=" + userId +
                ", entityType='" + entityType + '\'' +
                ", entityId='" + entityId + '\'' +
                ", isProcessed=" + isProcessed +
                ", createdAt=" + createdAt +
                '}';
    }

    // Builder pattern
    public static class Builder {
        private String eventType;
        private String eventName;
        private LocalDateTime eventTimestamp;
        private Long userId;
        private String userName;
        private String sessionId;
        private String ipAddress;
        private String userAgent;
        private String referrer;
        private String sourceService;
        private String entityType;
        private String entityId;
        private String category;
        private String subcategory;
        private String action;
        private BigDecimal value;
        private Integer quantity;
        private String currency = "USD";
        private String location;
        private String deviceType;
        private String browser;
        private String operatingSystem;
        private String properties;
        private String metadata;
        private String tags;
        private Boolean isProcessed = false;

        public Builder eventType(String eventType) {
            this.eventType = eventType;
            return this;
        }

        public Builder eventName(String eventName) {
            this.eventName = eventName;
            return this;
        }

        public Builder eventTimestamp(LocalDateTime eventTimestamp) {
            this.eventTimestamp = eventTimestamp;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder userName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder sessionId(String sessionId) {
            this.sessionId = sessionId;
            return this;
        }

        public Builder ipAddress(String ipAddress) {
            this.ipAddress = ipAddress;
            return this;
        }

        public Builder userAgent(String userAgent) {
            this.userAgent = userAgent;
            return this;
        }

        public Builder referrer(String referrer) {
            this.referrer = referrer;
            return this;
        }

        public Builder sourceService(String sourceService) {
            this.sourceService = sourceService;
            return this;
        }

        public Builder entityType(String entityType) {
            this.entityType = entityType;
            return this;
        }

        public Builder entityId(String entityId) {
            this.entityId = entityId;
            return this;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder subcategory(String subcategory) {
            this.subcategory = subcategory;
            return this;
        }

        public Builder action(String action) {
            this.action = action;
            return this;
        }

        public Builder value(BigDecimal value) {
            this.value = value;
            return this;
        }

        public Builder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder deviceType(String deviceType) {
            this.deviceType = deviceType;
            return this;
        }

        public Builder browser(String browser) {
            this.browser = browser;
            return this;
        }

        public Builder operatingSystem(String operatingSystem) {
            this.operatingSystem = operatingSystem;
            return this;
        }

        public Builder properties(String properties) {
            this.properties = properties;
            return this;
        }

        public Builder metadata(String metadata) {
            this.metadata = metadata;
            return this;
        }

        public Builder tags(String tags) {
            this.tags = tags;
            return this;
        }

        public Builder isProcessed(Boolean isProcessed) {
            this.isProcessed = isProcessed;
            return this;
        }

        public AnalyticsEvent build() {
            return new AnalyticsEvent(eventType, eventName, eventTimestamp);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
} 