package com.inventory.analyticsservice.service;

import com.inventory.analyticsservice.entity.AnalyticsEvent;
import com.inventory.analyticsservice.entity.AnalyticsReport;
import com.inventory.analyticsservice.entity.ReportStatus;
import com.inventory.analyticsservice.entity.ReportPriority;
import com.inventory.analyticsservice.entity.ReportAccessLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;

/**
 * Service interface for Analytics management operations.
 * Provides business logic for analytics processing, reporting, and data insights.
 */
public interface AnalyticsService {

    // Basic CRUD Operations
    AnalyticsEvent createAnalyticsEvent(AnalyticsEvent event);
    AnalyticsEvent updateAnalyticsEvent(Long eventId, AnalyticsEvent event);
    void deleteAnalyticsEvent(Long eventId);
    Optional<AnalyticsEvent> getAnalyticsEventById(Long eventId);
    List<AnalyticsEvent> getAllAnalyticsEvents();
    Page<AnalyticsEvent> getAllAnalyticsEvents(Pageable pageable);

    AnalyticsReport createAnalyticsReport(AnalyticsReport report);
    AnalyticsReport updateAnalyticsReport(Long reportId, AnalyticsReport report);
    void deleteAnalyticsReport(Long reportId);
    Optional<AnalyticsReport> getAnalyticsReportById(Long reportId);
    List<AnalyticsReport> getAllAnalyticsReports();
    Page<AnalyticsReport> getAllAnalyticsReports(Pageable pageable);

    // Event Management Operations
    void trackUserEvent(Long userId, String eventType, String eventData);
    void trackProductEvent(Long productId, String eventType, String eventData);
    void trackInventoryEvent(Long inventoryId, String eventType, String eventData);
    void trackOrderEvent(Long orderId, String eventType, String eventData);
    void trackSupplierEvent(Long supplierId, String eventType, String eventData);
    void trackSystemEvent(String eventType, String eventData);
    void trackCustomEvent(String entityType, Long entityId, String eventType, String eventData);
    void trackPageView(String pageUrl, String userId, String sessionId);
    void trackUserAction(String action, String userId, String sessionId, Map<String, Object> parameters);
    void trackError(String errorType, String errorMessage, String stackTrace, String userId);

    // Event Query Operations
    List<AnalyticsEvent> getEventsByEntityType(String entityType);
    Page<AnalyticsEvent> getEventsByEntityType(String entityType, Pageable pageable);
    List<AnalyticsEvent> getEventsByEntityId(String entityType, Long entityId);
    List<AnalyticsEvent> getEventsByEventType(String eventType);
    Page<AnalyticsEvent> getEventsByEventType(String eventType, Pageable pageable);
    List<AnalyticsEvent> getEventsByUserId(Long userId);
    List<AnalyticsEvent> getEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    Page<AnalyticsEvent> getEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<AnalyticsEvent> getEventsByDate(LocalDateTime date);
    List<AnalyticsEvent> getRecentEvents(int limit);
    List<AnalyticsEvent> getEventsBySessionId(String sessionId);

    // Report Management Operations
    void updateReportStatus(Long reportId, ReportStatus status);
    void changeReportPriority(Long reportId, ReportPriority priority);
    void changeReportAccessLevel(Long reportId, ReportAccessLevel accessLevel);
    void scheduleReport(Long reportId, LocalDateTime scheduledTime);
    void rescheduleReport(Long reportId, LocalDateTime newScheduledTime);
    void cancelReport(Long reportId, String cancellationReason);
    void archiveReport(Long reportId);
    void restoreReport(Long reportId);

    // Report Query Operations
    List<AnalyticsReport> getReportsByStatus(ReportStatus status);
    Page<AnalyticsReport> getReportsByStatus(ReportStatus status, Pageable pageable);
    List<AnalyticsReport> getReportsByPriority(ReportPriority priority);
    List<AnalyticsReport> getReportsByAccessLevel(ReportAccessLevel accessLevel);
    List<AnalyticsReport> getReportsByDateRange(LocalDateTime startDate, LocalDateTime endDate);
    List<AnalyticsReport> getReportsByDate(LocalDateTime date);
    List<AnalyticsReport> getScheduledReports();
    List<AnalyticsReport> getOverdueReports();
    List<AnalyticsReport> getReportsByCreator(Long creatorId);
    List<AnalyticsReport> getReportsByAssignee(Long assigneeId);

    // Business Intelligence Operations
    Map<String, Object> getSalesAnalytics(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getInventoryAnalytics(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getCustomerAnalytics(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getProductAnalytics(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getSupplierAnalytics(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getOrderAnalytics(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getSystemPerformanceAnalytics(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getUserBehaviorAnalytics(LocalDateTime startDate, LocalDateTime endDate);

    // Dashboard Operations
    Map<String, Object> getExecutiveDashboard();
    Map<String, Object> getInventoryDashboard();
    Map<String, Object> getSalesDashboard();
    Map<String, Object> getCustomerDashboard();
    Map<String, Object> getProductDashboard();
    Map<String, Object> getSupplierDashboard();
    Map<String, Object> getOrderDashboard();
    Map<String, Object> getSystemDashboard();
    Map<String, Object> getCustomDashboard(String dashboardType, Map<String, Object> parameters);

    // KPI Operations
    Map<String, Object> getSalesKPIs(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getInventoryKPIs(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getCustomerKPIs(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getProductKPIs(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getSupplierKPIs(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getOrderKPIs(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getSystemKPIs(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getCustomKPIs(String kpiType, Map<String, Object> parameters);

    // Trend Analysis Operations
    List<Object> getSalesTrends(LocalDateTime startDate, LocalDateTime endDate, String granularity);
    List<Object> getInventoryTrends(LocalDateTime startDate, LocalDateTime endDate, String granularity);
    List<Object> getCustomerTrends(LocalDateTime startDate, LocalDateTime endDate, String granularity);
    List<Object> getProductTrends(LocalDateTime startDate, LocalDateTime endDate, String granularity);
    List<Object> getSupplierTrends(LocalDateTime startDate, LocalDateTime endDate, String granularity);
    List<Object> getOrderTrends(LocalDateTime startDate, LocalDateTime endDate, String granularity);
    List<Object> getSystemTrends(LocalDateTime startDate, LocalDateTime endDate, String granularity);
    List<Object> getCustomTrends(String trendType, LocalDateTime startDate, LocalDateTime endDate, String granularity);

    // Predictive Analytics Operations
    Map<String, Object> predictSalesForecast(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> predictInventoryDemand(Long productId, int daysAhead);
    Map<String, Object> predictCustomerChurn(Long customerId);
    Map<String, Object> predictProductPerformance(Long productId);
    Map<String, Object> predictSupplierPerformance(Long supplierId);
    Map<String, Object> predictOrderVolume(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> predictSystemLoad(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> predictCustomMetric(String metricType, Map<String, Object> parameters);

    // Data Mining Operations
    List<Object> findCustomerSegments();
    List<Object> findProductAssociations();
    List<Object> findAnomalies(String dataType, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> findPatterns(String patternType, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> findCorrelations(String metric1, String metric2, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> findOutliers(String dataType, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> findSeasonality(String dataType, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> findCustomInsights(String insightType, Map<String, Object> parameters);

    // Report Generation Operations
    AnalyticsReport generateSalesReport(LocalDateTime startDate, LocalDateTime endDate, String reportType);
    AnalyticsReport generateInventoryReport(LocalDateTime startDate, LocalDateTime endDate, String reportType);
    AnalyticsReport generateCustomerReport(LocalDateTime startDate, LocalDateTime endDate, String reportType);
    AnalyticsReport generateProductReport(LocalDateTime startDate, LocalDateTime endDate, String reportType);
    AnalyticsReport generateSupplierReport(LocalDateTime startDate, LocalDateTime endDate, String reportType);
    AnalyticsReport generateOrderReport(LocalDateTime startDate, LocalDateTime endDate, String reportType);
    AnalyticsReport generateSystemReport(LocalDateTime startDate, LocalDateTime endDate, String reportType);
    AnalyticsReport generateCustomReport(String reportType, Map<String, Object> parameters);

    // Data Export Operations
    String exportAnalyticsData(String dataType, LocalDateTime startDate, LocalDateTime endDate, String format);
    String exportReportData(Long reportId, String format);
    String exportDashboardData(String dashboardType, String format);
    String exportKPIData(String kpiType, LocalDateTime startDate, LocalDateTime endDate, String format);
    String exportTrendData(String trendType, LocalDateTime startDate, LocalDateTime endDate, String format);
    String exportCustomData(String dataType, Map<String, Object> parameters, String format);

    // Real-time Analytics Operations
    Map<String, Object> getRealTimeSalesMetrics();
    Map<String, Object> getRealTimeInventoryMetrics();
    Map<String, Object> getRealTimeCustomerMetrics();
    Map<String, Object> getRealTimeProductMetrics();
    Map<String, Object> getRealTimeSupplierMetrics();
    Map<String, Object> getRealTimeOrderMetrics();
    Map<String, Object> getRealTimeSystemMetrics();
    Map<String, Object> getRealTimeCustomMetrics(String metricType);

    // Alert Operations
    void createAnalyticsAlert(String alertType, String condition, String threshold, String recipient);
    void updateAnalyticsAlert(Long alertId, String condition, String threshold);
    void deleteAnalyticsAlert(Long alertId);
    void enableAnalyticsAlert(Long alertId);
    void disableAnalyticsAlert(Long alertId);
    List<Object> getActiveAlerts();
    List<Object> getAlertHistory(LocalDateTime startDate, LocalDateTime endDate);
    void triggerAlert(String alertType, String message, String severity);

    // Data Quality Operations
    Map<String, Object> checkDataQuality(String dataType, LocalDateTime startDate, LocalDateTime endDate);
    List<String> getDataQualityIssues(String dataType);
    void fixDataQualityIssue(String issueId, String fixAction);
    Map<String, Object> getDataQualityMetrics();
    boolean isDataConsistent(String dataType);
    List<String> getDataInconsistencies(String dataType);
    void validateDataIntegrity(String dataType);
    List<String> getDataValidationErrors(String dataType);

    // Performance Optimization Operations
    void optimizeAnalyticsQueries();
    void rebuildAnalyticsIndexes();
    void cleanupOldAnalyticsData(int daysThreshold);
    void archiveAnalyticsData(LocalDateTime cutoffDate);
    void restoreAnalyticsData(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getAnalyticsPerformanceMetrics();
    List<String> getPerformanceIssues();
    void optimizeAnalyticsPerformance();

    // Integration Operations
    void syncAnalyticsData(String dataSource, LocalDateTime startDate, LocalDateTime endDate);
    void importAnalyticsData(String dataSource, String dataFormat, String dataContent);
    void exportAnalyticsDataToExternal(String destination, String dataType, LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getIntegrationStatus(String integrationType);
    List<String> getIntegrationIssues(String integrationType);
    void testIntegration(String integrationType);
    void repairIntegration(String integrationType);

    // Audit and Compliance Operations
    List<Object> getAnalyticsAuditLogs(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getDataAccessLogs(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getReportAccessLogs(Long reportId, LocalDateTime startDate, LocalDateTime endDate);
    void logAnalyticsActivity(String activity, String details, String userId);
    Map<String, Object> getComplianceReport(String complianceType, LocalDateTime startDate, LocalDateTime endDate);
    boolean isCompliant(String complianceType);
    List<String> getComplianceIssues(String complianceType);
    void generateComplianceReport(String complianceType);

    // Search and Filter Operations
    Page<AnalyticsEvent> searchAnalyticsEvents(String searchTerm, Pageable pageable);
    Page<AnalyticsReport> searchAnalyticsReports(String searchTerm, Pageable pageable);
    Page<AnalyticsEvent> searchAnalyticsEventsAdvanced(String entityType, String eventType, Long entityId,
                                                      LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    Page<AnalyticsReport> searchAnalyticsReportsAdvanced(ReportStatus status, ReportPriority priority,
                                                        ReportAccessLevel accessLevel, LocalDateTime startDate,
                                                        LocalDateTime endDate, Pageable pageable);

    // Bulk Operations
    List<AnalyticsEvent> createAnalyticsEvents(List<AnalyticsEvent> events);
    List<AnalyticsReport> createAnalyticsReports(List<AnalyticsReport> reports);
    void deleteAnalyticsEvents(List<Long> eventIds);
    void deleteAnalyticsReports(List<Long> reportIds);
    void updateAnalyticsEventStatuses(List<Long> eventIds, String status);
    void updateAnalyticsReportStatuses(List<Long> reportIds, ReportStatus status);
    void changeAnalyticsReportPriorities(List<Long> reportIds, ReportPriority priority);
    void changeAnalyticsReportAccessLevels(List<Long> reportIds, ReportAccessLevel accessLevel);

    // Statistics Operations
    long getTotalAnalyticsEventCount();
    long getTotalAnalyticsReportCount();
    long getAnalyticsEventsByEntityTypeCount(String entityType);
    long getAnalyticsEventsByEventTypeCount(String eventType);
    long getAnalyticsReportsByStatusCount(ReportStatus status);
    long getAnalyticsReportsByPriorityCount(ReportPriority priority);
    Map<String, Object> getAnalyticsEventStatistics(LocalDateTime startDate, LocalDateTime endDate);
    Map<String, Object> getAnalyticsReportStatistics(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getAnalyticsEventDistribution();
    List<Object> getAnalyticsReportDistribution();

    // Health Check Operations
    boolean isServiceHealthy();
    long getDatabaseConnectionCount();
    double getAverageResponseTime();
    List<String> getServiceStatus();
    long getAnalyticsCacheSize();
    double getAnalyticsCacheHitRate();
    boolean isAnalyticsDataConsistent();
    List<String> getAnalyticsDataIssues();
    boolean areAnalyticsQueriesOptimized();
    List<String> getAnalyticsQueryIssues();
    boolean isRealTimeProcessingHealthy();
    List<String> getRealTimeProcessingIssues();
    boolean isDataPipelineHealthy();
    List<String> getDataPipelineIssues();
} 