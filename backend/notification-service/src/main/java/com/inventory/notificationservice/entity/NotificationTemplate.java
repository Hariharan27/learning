package com.inventory.notificationservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "notification_templates")
@EntityListeners(AuditingEntityListener.class)
public class NotificationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Template name is required")
    @Size(max = 100, message = "Template name must not exceed 100 characters")
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(name = "description")
    private String description;

    @NotBlank(message = "Template code is required")
    @Size(max = 50, message = "Template code must not exceed 50 characters")
    @Column(name = "template_code", unique = true, nullable = false)
    private String templateCode;

    @NotNull(message = "Notification type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false)
    private NotificationType notificationType;

    @NotNull(message = "Channel is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private NotificationChannel channel;

    @NotBlank(message = "Subject template is required")
    @Size(max = 200, message = "Subject template must not exceed 200 characters")
    @Column(name = "subject_template", nullable = false)
    private String subjectTemplate;

    @NotBlank(message = "Content template is required")
    @Column(name = "content_template", columnDefinition = "TEXT", nullable = false)
    private String contentTemplate;

    @Column(name = "html_template", columnDefinition = "TEXT")
    private String htmlTemplate;

    @Column(name = "text_template", columnDefinition = "TEXT")
    private String textTemplate;

    @Column(name = "sms_template", columnDefinition = "TEXT")
    private String smsTemplate;

    @Column(name = "push_template", columnDefinition = "TEXT")
    private String pushTemplate;

    @Column(name = "variables", columnDefinition = "JSONB")
    private String variables;

    @Column(name = "default_priority")
    @Enumerated(EnumType.STRING)
    private NotificationPriority defaultPriority = NotificationPriority.NORMAL;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @Column(name = "version")
    private Integer version = 1;

    @Column(name = "language", length = 5)
    private String language = "en";

    @Column(name = "category")
    private String category;

    @Column(name = "tags")
    private String tags;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public NotificationTemplate() {}

    public NotificationTemplate(String name, String templateCode, NotificationType notificationType, NotificationChannel channel, String subjectTemplate, String contentTemplate) {
        this.name = name;
        this.templateCode = templateCode;
        this.notificationType = notificationType;
        this.channel = channel;
        this.subjectTemplate = subjectTemplate;
        this.contentTemplate = contentTemplate;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTemplateCode() {
        return templateCode;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public String getSubjectTemplate() {
        return subjectTemplate;
    }

    public void setSubjectTemplate(String subjectTemplate) {
        this.subjectTemplate = subjectTemplate;
    }

    public String getContentTemplate() {
        return contentTemplate;
    }

    public void setContentTemplate(String contentTemplate) {
        this.contentTemplate = contentTemplate;
    }

    public String getHtmlTemplate() {
        return htmlTemplate;
    }

    public void setHtmlTemplate(String htmlTemplate) {
        this.htmlTemplate = htmlTemplate;
    }

    public String getTextTemplate() {
        return textTemplate;
    }

    public void setTextTemplate(String textTemplate) {
        this.textTemplate = textTemplate;
    }

    public String getSmsTemplate() {
        return smsTemplate;
    }

    public void setSmsTemplate(String smsTemplate) {
        this.smsTemplate = smsTemplate;
    }

    public String getPushTemplate() {
        return pushTemplate;
    }

    public void setPushTemplate(String pushTemplate) {
        this.pushTemplate = pushTemplate;
    }

    public String getVariables() {
        return variables;
    }

    public void setVariables(String variables) {
        this.variables = variables;
    }

    public NotificationPriority getDefaultPriority() {
        return defaultPriority;
    }

    public void setDefaultPriority(NotificationPriority defaultPriority) {
        this.defaultPriority = defaultPriority;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Business methods
    public boolean isActive() {
        return isActive;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public boolean isEmailTemplate() {
        return NotificationChannel.EMAIL.equals(channel);
    }

    public boolean isSmsTemplate() {
        return NotificationChannel.SMS.equals(channel);
    }

    public boolean isPushTemplate() {
        return NotificationChannel.PUSH.equals(channel);
    }

    public boolean isInAppTemplate() {
        return NotificationChannel.IN_APP.equals(channel);
    }

    public boolean isWebhookTemplate() {
        return NotificationChannel.WEBHOOK.equals(channel);
    }

    public boolean isOrderRelated() {
        return notificationType.name().startsWith("ORDER_");
    }

    public boolean isInventoryRelated() {
        return notificationType.name().contains("STOCK") || notificationType.name().contains("INVENTORY");
    }

    public boolean isSecurityRelated() {
        return notificationType.name().contains("SECURITY") || notificationType.name().contains("PASSWORD");
    }

    public boolean isSystemRelated() {
        return notificationType.name().contains("SYSTEM") || notificationType.name().contains("MAINTENANCE");
    }

    public void activate() {
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public void setAsDefault() {
        this.isDefault = true;
    }

    public void removeDefault() {
        this.isDefault = false;
    }

    public void incrementVersion() {
        this.version++;
    }

    public String getTemplateForChannel() {
        switch (channel) {
            case EMAIL:
                return htmlTemplate != null ? htmlTemplate : contentTemplate;
            case SMS:
                return smsTemplate != null ? smsTemplate : contentTemplate;
            case PUSH:
                return pushTemplate != null ? pushTemplate : contentTemplate;
            case IN_APP:
                return textTemplate != null ? textTemplate : contentTemplate;
            default:
                return contentTemplate;
        }
    }

    public boolean hasChannelSpecificTemplate() {
        switch (channel) {
            case EMAIL:
                return htmlTemplate != null;
            case SMS:
                return smsTemplate != null;
            case PUSH:
                return pushTemplate != null;
            case IN_APP:
                return textTemplate != null;
            default:
                return false;
        }
    }

    public String getFullTemplateCode() {
        return templateCode + "_v" + version + "_" + language;
    }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationTemplate that = (NotificationTemplate) o;
        return Objects.equals(id, that.id) && Objects.equals(templateCode, that.templateCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, templateCode);
    }

    @Override
    public String toString() {
        return "NotificationTemplate{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", templateCode='" + templateCode + '\'' +
                ", notificationType=" + notificationType +
                ", channel=" + channel +
                ", isActive=" + isActive +
                ", version=" + version +
                ", createdAt=" + createdAt +
                '}';
    }

    // Builder pattern
    public static class Builder {
        private String name;
        private String description;
        private String templateCode;
        private NotificationType notificationType;
        private NotificationChannel channel;
        private String subjectTemplate;
        private String contentTemplate;
        private String htmlTemplate;
        private String textTemplate;
        private String smsTemplate;
        private String pushTemplate;
        private String variables;
        private NotificationPriority defaultPriority = NotificationPriority.NORMAL;
        private Boolean isActive = true;
        private Boolean isDefault = false;
        private Integer version = 1;
        private String language = "en";
        private String category;
        private String tags;
        private Long createdBy;
        private Long updatedBy;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder templateCode(String templateCode) {
            this.templateCode = templateCode;
            return this;
        }

        public Builder notificationType(NotificationType notificationType) {
            this.notificationType = notificationType;
            return this;
        }

        public Builder channel(NotificationChannel channel) {
            this.channel = channel;
            return this;
        }

        public Builder subjectTemplate(String subjectTemplate) {
            this.subjectTemplate = subjectTemplate;
            return this;
        }

        public Builder contentTemplate(String contentTemplate) {
            this.contentTemplate = contentTemplate;
            return this;
        }

        public Builder htmlTemplate(String htmlTemplate) {
            this.htmlTemplate = htmlTemplate;
            return this;
        }

        public Builder textTemplate(String textTemplate) {
            this.textTemplate = textTemplate;
            return this;
        }

        public Builder smsTemplate(String smsTemplate) {
            this.smsTemplate = smsTemplate;
            return this;
        }

        public Builder pushTemplate(String pushTemplate) {
            this.pushTemplate = pushTemplate;
            return this;
        }

        public Builder variables(String variables) {
            this.variables = variables;
            return this;
        }

        public Builder defaultPriority(NotificationPriority defaultPriority) {
            this.defaultPriority = defaultPriority;
            return this;
        }

        public Builder isActive(Boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public Builder isDefault(Boolean isDefault) {
            this.isDefault = isDefault;
            return this;
        }

        public Builder version(Integer version) {
            this.version = version;
            return this;
        }

        public Builder language(String language) {
            this.language = language;
            return this;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder tags(String tags) {
            this.tags = tags;
            return this;
        }

        public Builder createdBy(Long createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public Builder updatedBy(Long updatedBy) {
            this.updatedBy = updatedBy;
            return this;
        }

        public NotificationTemplate build() {
            return new NotificationTemplate(name, templateCode, notificationType, channel, subjectTemplate, contentTemplate);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
} 