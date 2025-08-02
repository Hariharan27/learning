package com.inventory.analyticsservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "analytics_reports")
@EntityListeners(AuditingEntityListener.class)
public class AnalyticsReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Report name is required")
    @Size(max = 200, message = "Report name must not exceed 200 characters")
    @Column(name = "report_name", nullable = false)
    private String reportName;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(name = "description")
    private String description;

    @NotBlank(message = "Report type is required")
    @Size(max = 100, message = "Report type must not exceed 100 characters")
    @Column(name = "report_type", nullable = false)
    private String reportType;

    @NotNull(message = "Report status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReportStatus status = ReportStatus.PENDING;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "file_format")
    private String fileFormat;

    @Column(name = "total_records")
    private Long totalRecords;

    @Column(name = "total_value", precision = 15, scale = 2)
    private BigDecimal totalValue;

    @Column(name = "currency", length = 3)
    private String currency = "USD";

    @Column(name = "date_from")
    private LocalDateTime dateFrom;

    @Column(name = "date_to")
    private LocalDateTime dateTo;

    @Column(name = "filters", columnDefinition = "JSONB")
    private String filters;

    @Column(name = "parameters", columnDefinition = "JSONB")
    private String parameters;

    @Column(name = "metadata", columnDefinition = "JSONB")
    private String metadata;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    private Integer maxRetries = 3;

    @Column(name = "priority")
    @Enumerated(EnumType.STRING)
    private ReportPriority priority = ReportPriority.NORMAL;

    @Column(name = "is_scheduled")
    private Boolean isScheduled = false;

    @Column(name = "schedule_cron")
    private String scheduleCron;

    @Column(name = "next_run_at")
    private LocalDateTime nextRunAt;

    @Column(name = "created_by")
    private Long createdBy;

    @Size(max = 100, message = "Created by name must not exceed 100 characters")
    @Column(name = "created_by_name")
    private String createdByName;

    @Column(name = "is_public")
    private Boolean isPublic = false;

    @Column(name = "access_level")
    @Enumerated(EnumType.STRING)
    private ReportAccessLevel accessLevel = ReportAccessLevel.PRIVATE;

    @Column(name = "tags")
    private String tags;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public AnalyticsReport() {}

    public AnalyticsReport(String reportName, String reportType) {
        this.reportName = reportName;
        this.reportType = reportType;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getFileFormat() {
        return fileFormat;
    }

    public void setFileFormat(String fileFormat) {
        this.fileFormat = fileFormat;
    }

    public Long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(Long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDateTime getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(LocalDateTime dateFrom) {
        this.dateFrom = dateFrom;
    }

    public LocalDateTime getDateTo() {
        return dateTo;
    }

    public void setDateTo(LocalDateTime dateTo) {
        this.dateTo = dateTo;
    }

    public String getFilters() {
        return filters;
    }

    public void setFilters(String filters) {
        this.filters = filters;
    }

    public String getParameters() {
        return parameters;
    }

    public void setParameters(String parameters) {
        this.parameters = parameters;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public Integer getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
    }

    public ReportPriority getPriority() {
        return priority;
    }

    public void setPriority(ReportPriority priority) {
        this.priority = priority;
    }

    public Boolean getIsScheduled() {
        return isScheduled;
    }

    public void setIsScheduled(Boolean isScheduled) {
        this.isScheduled = isScheduled;
    }

    public String getScheduleCron() {
        return scheduleCron;
    }

    public void setScheduleCron(String scheduleCron) {
        this.scheduleCron = scheduleCron;
    }

    public LocalDateTime getNextRunAt() {
        return nextRunAt;
    }

    public void setNextRunAt(LocalDateTime nextRunAt) {
        this.nextRunAt = nextRunAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public ReportAccessLevel getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(ReportAccessLevel accessLevel) {
        this.accessLevel = accessLevel;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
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
    public boolean isPending() {
        return ReportStatus.PENDING.equals(status);
    }

    public boolean isProcessing() {
        return ReportStatus.PROCESSING.equals(status);
    }

    public boolean isCompleted() {
        return ReportStatus.COMPLETED.equals(status);
    }

    public boolean isFailed() {
        return ReportStatus.FAILED.equals(status);
    }

    public boolean isCancelled() {
        return ReportStatus.CANCELLED.equals(status);
    }

    public boolean isScheduled() {
        return isScheduled;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public boolean isPrivate() {
        return !isPublic;
    }

    public boolean hasFile() {
        return filePath != null && !filePath.isEmpty();
    }

    public boolean hasError() {
        return errorMessage != null && !errorMessage.isEmpty();
    }

    public boolean canRetry() {
        return isFailed() && retryCount < maxRetries;
    }

    public boolean isHighPriority() {
        return ReportPriority.HIGH.equals(priority) || ReportPriority.URGENT.equals(priority);
    }

    public boolean isUrgent() {
        return ReportPriority.URGENT.equals(priority);
    }

    public void startProcessing() {
        this.status = ReportStatus.PROCESSING;
        this.generatedAt = LocalDateTime.now();
    }

    public void complete() {
        this.status = ReportStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void fail(String errorMessage) {
        this.status = ReportStatus.FAILED;
        this.errorMessage = errorMessage;
    }

    public void cancel() {
        this.status = ReportStatus.CANCELLED;
    }

    public void incrementRetryCount() {
        this.retryCount++;
    }

    public long getProcessingTime() {
        if (generatedAt != null && completedAt != null) {
            return java.time.Duration.between(generatedAt, completedAt).toMillis();
        }
        return 0;
    }

    public boolean isReadyToRun() {
        return isScheduled && nextRunAt != null && LocalDateTime.now().isAfter(nextRunAt);
    }

    public String getStatusSummary() {
        switch (status) {
            case PENDING:
                return "Pending generation";
            case PROCESSING:
                return "Currently processing";
            case COMPLETED:
                return "Successfully completed";
            case FAILED:
                return "Failed to generate";
            case CANCELLED:
                return "Cancelled";
            default:
                return "Unknown status";
        }
    }

    public boolean isSalesReport() {
        return "SALES".equals(reportType);
    }

    public boolean isInventoryReport() {
        return "INVENTORY".equals(reportType);
    }

    public boolean isFinancialReport() {
        return "FINANCIAL".equals(reportType);
    }

    public boolean isUserReport() {
        return "USER".equals(reportType);
    }

    public boolean isCustomReport() {
        return "CUSTOM".equals(reportType);
    }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AnalyticsReport that = (AnalyticsReport) o;
        return Objects.equals(id, that.id) && Objects.equals(reportName, that.reportName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, reportName);
    }

    @Override
    public String toString() {
        return "AnalyticsReport{" +
                "id=" + id +
                ", reportName='" + reportName + '\'' +
                ", reportType='" + reportType + '\'' +
                ", status=" + status +
                ", priority=" + priority +
                ", createdAt=" + createdAt +
                '}';
    }

    // Builder pattern
    public static class Builder {
        private String reportName;
        private String description;
        private String reportType;
        private ReportStatus status = ReportStatus.PENDING;
        private LocalDateTime dateFrom;
        private LocalDateTime dateTo;
        private String filters;
        private String parameters;
        private String metadata;
        private ReportPriority priority = ReportPriority.NORMAL;
        private Boolean isScheduled = false;
        private String scheduleCron;
        private Long createdBy;
        private String createdByName;
        private Boolean isPublic = false;
        private ReportAccessLevel accessLevel = ReportAccessLevel.PRIVATE;
        private String tags;
        private Integer maxRetries = 3;

        public Builder reportName(String reportName) {
            this.reportName = reportName;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder reportType(String reportType) {
            this.reportType = reportType;
            return this;
        }

        public Builder status(ReportStatus status) {
            this.status = status;
            return this;
        }

        public Builder dateFrom(LocalDateTime dateFrom) {
            this.dateFrom = dateFrom;
            return this;
        }

        public Builder dateTo(LocalDateTime dateTo) {
            this.dateTo = dateTo;
            return this;
        }

        public Builder filters(String filters) {
            this.filters = filters;
            return this;
        }

        public Builder parameters(String parameters) {
            this.parameters = parameters;
            return this;
        }

        public Builder metadata(String metadata) {
            this.metadata = metadata;
            return this;
        }

        public Builder priority(ReportPriority priority) {
            this.priority = priority;
            return this;
        }

        public Builder isScheduled(Boolean isScheduled) {
            this.isScheduled = isScheduled;
            return this;
        }

        public Builder scheduleCron(String scheduleCron) {
            this.scheduleCron = scheduleCron;
            return this;
        }

        public Builder createdBy(Long createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public Builder createdByName(String createdByName) {
            this.createdByName = createdByName;
            return this;
        }

        public Builder isPublic(Boolean isPublic) {
            this.isPublic = isPublic;
            return this;
        }

        public Builder accessLevel(ReportAccessLevel accessLevel) {
            this.accessLevel = accessLevel;
            return this;
        }

        public Builder tags(String tags) {
            this.tags = tags;
            return this;
        }

        public Builder maxRetries(Integer maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public AnalyticsReport build() {
            return new AnalyticsReport(reportName, reportType);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
} 