package com.inventory.analyticsservice.repository;

import com.inventory.analyticsservice.entity.AnalyticsReport;
import com.inventory.analyticsservice.entity.ReportAccessLevel;
import com.inventory.analyticsservice.entity.ReportPriority;
import com.inventory.analyticsservice.entity.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnalyticsReportRepository extends JpaRepository<AnalyticsReport, Long> {

    // Basic CRUD Operations
    Optional<AnalyticsReport> findByReportId(String reportId);
    boolean existsByReportId(String reportId);

    // Report Name Queries
    List<AnalyticsReport> findByReportName(String reportName);
    Page<AnalyticsReport> findByReportName(String reportName, Pageable pageable);
    List<AnalyticsReport> findByReportNameContaining(String reportName);

    // Status-based Queries
    List<AnalyticsReport> findByStatus(ReportStatus status);
    Page<AnalyticsReport> findByStatus(ReportStatus status, Pageable pageable);
    List<AnalyticsReport> findByStatusIn(List<ReportStatus> statuses);
    Page<AnalyticsReport> findByStatusIn(List<ReportStatus> statuses, Pageable pageable);

    // Priority-based Queries
    List<AnalyticsReport> findByPriority(ReportPriority priority);
    Page<AnalyticsReport> findByPriority(ReportPriority priority, Pageable pageable);
    List<AnalyticsReport> findByPriorityGreaterThanEqual(ReportPriority priority);

    // Access Level Queries
    List<AnalyticsReport> findByAccessLevel(ReportAccessLevel accessLevel);
    Page<AnalyticsReport> findByAccessLevel(ReportAccessLevel accessLevel, Pageable pageable);
    List<AnalyticsReport> findByAccessLevelIn(List<ReportAccessLevel> accessLevels);

    // User-based Queries
    List<AnalyticsReport> findByCreatedBy(Long createdBy);
    Page<AnalyticsReport> findByCreatedBy(Long createdBy, Pageable pageable);
    List<AnalyticsReport> findByCreatedByAndStatus(Long createdBy, ReportStatus status);

    // Report Type Queries
    List<AnalyticsReport> findByReportType(String reportType);
    Page<AnalyticsReport> findByReportType(String reportType, Pageable pageable);
    List<AnalyticsReport> findByReportTypeIn(List<String> reportTypes);

    // Format-based Queries
    List<AnalyticsReport> findByOutputFormat(String outputFormat);
    List<AnalyticsReport> findByOutputFormatIn(List<String> outputFormats);

    // Schedule-based Queries
    List<AnalyticsReport> findByIsScheduledTrue();
    List<AnalyticsReport> findByIsScheduledFalse();
    List<AnalyticsReport> findByIsScheduled(Boolean isScheduled);

    // Date Range Queries
    List<AnalyticsReport> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    Page<AnalyticsReport> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<AnalyticsReport> findByCreatedAtAfter(LocalDateTime date);
    List<AnalyticsReport> findByCreatedAtBefore(LocalDateTime date);

    // Updated Date Queries
    List<AnalyticsReport> findByUpdatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<AnalyticsReport> findByUpdatedAtAfter(LocalDateTime date);
    List<AnalyticsReport> findByUpdatedAtBefore(LocalDateTime date);

    // Scheduled Date Queries
    List<AnalyticsReport> findByScheduledAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<AnalyticsReport> findByScheduledAtBefore(LocalDateTime date);
    List<AnalyticsReport> findByScheduledAtAfter(LocalDateTime date);

    // Completed Date Queries
    List<AnalyticsReport> findByCompletedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<AnalyticsReport> findByCompletedAtAfter(LocalDateTime date);
    List<AnalyticsReport> findByCompletedAtBefore(LocalDateTime date);

    // File Size Queries
    List<AnalyticsReport> findByFileSizeGreaterThan(Long fileSize);
    List<AnalyticsReport> findByFileSizeLessThan(Long fileSize);
    List<AnalyticsReport> findByFileSizeBetween(Long minFileSize, Long maxFileSize);

    // Processing Time Queries
    List<AnalyticsReport> findByProcessingTimeGreaterThan(Long processingTime);
    List<AnalyticsReport> findByProcessingTimeLessThan(Long processingTime);
    List<AnalyticsReport> findByProcessingTimeBetween(Long minProcessingTime, Long maxProcessingTime);

    // Advanced Search Queries
    @Query("SELECT ar FROM AnalyticsReport ar WHERE " +
           "(:reportName IS NULL OR ar.reportName LIKE %:reportName%) AND " +
           "(:reportType IS NULL OR ar.reportType = :reportType) AND " +
           "(:status IS NULL OR ar.status = :status) AND " +
           "(:priority IS NULL OR ar.priority = :priority) AND " +
           "(:accessLevel IS NULL OR ar.accessLevel = :accessLevel) AND " +
           "(:createdBy IS NULL OR ar.createdBy = :createdBy) AND " +
           "(:outputFormat IS NULL OR ar.outputFormat = :outputFormat) AND " +
           "(:isScheduled IS NULL OR ar.isScheduled = :isScheduled)")
    Page<AnalyticsReport> findReportsByCriteria(
            @Param("reportName") String reportName,
            @Param("reportType") String reportType,
            @Param("status") ReportStatus status,
            @Param("priority") ReportPriority priority,
            @Param("accessLevel") ReportAccessLevel accessLevel,
            @Param("createdBy") Long createdBy,
            @Param("outputFormat") String outputFormat,
            @Param("isScheduled") Boolean isScheduled,
            Pageable pageable);

    // Statistics Queries
    @Query("SELECT COUNT(ar) FROM AnalyticsReport ar WHERE ar.status = :status")
    long countByStatus(@Param("status") ReportStatus status);

    @Query("SELECT COUNT(ar) FROM AnalyticsReport ar WHERE ar.createdBy = :createdBy")
    long countByCreatedBy(@Param("createdBy") Long createdBy);

    @Query("SELECT COUNT(ar) FROM AnalyticsReport ar WHERE ar.reportType = :reportType")
    long countByReportType(@Param("reportType") String reportType);

    @Query("SELECT COUNT(ar) FROM AnalyticsReport ar WHERE ar.accessLevel = :accessLevel")
    long countByAccessLevel(@Param("accessLevel") ReportAccessLevel accessLevel);

    @Query("SELECT COUNT(ar) FROM AnalyticsReport ar WHERE ar.createdAt BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Performance Queries
    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.status = 'PENDING' ORDER BY ar.priority DESC, ar.createdAt ASC")
    List<AnalyticsReport> findPendingReportsOrderByPriority();

    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.status = 'PROCESSING' ORDER BY ar.startedAt ASC")
    List<AnalyticsReport> findProcessingReports();

    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.status = 'COMPLETED' ORDER BY ar.completedAt DESC")
    List<AnalyticsReport> findRecentlyCompletedReports();

    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.status = 'FAILED' ORDER BY ar.updatedAt DESC")
    List<AnalyticsReport> findFailedReports();

    // Business Logic Queries
    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.isScheduled = true AND ar.scheduledAt <= :now ORDER BY ar.scheduledAt ASC")
    List<AnalyticsReport> findScheduledReportsToProcess(@Param("now") LocalDateTime now);

    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.status = 'COMPLETED' AND ar.accessLevel = :accessLevel ORDER BY ar.completedAt DESC")
    List<AnalyticsReport> findCompletedReportsByAccessLevel(@Param("accessLevel") ReportAccessLevel accessLevel);

    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.createdBy = :createdBy AND ar.status IN ('PENDING', 'PROCESSING', 'COMPLETED') ORDER BY ar.createdAt DESC")
    List<AnalyticsReport> findActiveReportsByUser(@Param("createdBy") Long createdBy);

    // Audit Queries
    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.updatedAt BETWEEN :startDate AND :endDate ORDER BY ar.updatedAt DESC")
    List<AnalyticsReport> findRecentlyUpdatedReports(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.createdBy = :createdBy AND ar.createdAt >= :since ORDER BY ar.createdAt DESC")
    List<AnalyticsReport> findRecentReportsByUser(@Param("createdBy") Long createdBy, @Param("since") LocalDateTime since);

    // Analytics Queries
    @Query("SELECT ar.status, COUNT(ar) FROM AnalyticsReport ar WHERE ar.createdAt BETWEEN :startDate AND :endDate GROUP BY ar.status")
    List<Object[]> countReportsByStatusInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT ar.reportType, COUNT(ar) FROM AnalyticsReport ar WHERE ar.createdAt BETWEEN :startDate AND :endDate GROUP BY ar.reportType")
    List<Object[]> countReportsByTypeInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT ar.createdBy, COUNT(ar) FROM AnalyticsReport ar WHERE ar.createdAt BETWEEN :startDate AND :endDate GROUP BY ar.createdBy ORDER BY COUNT(ar) DESC")
    List<Object[]> countReportsByUserInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // File Management Queries
    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.status = 'COMPLETED' AND ar.filePath IS NOT NULL ORDER BY ar.completedAt DESC")
    List<AnalyticsReport> findCompletedReportsWithFiles();

    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.status = 'COMPLETED' AND ar.fileSize > :minFileSize ORDER BY ar.fileSize DESC")
    List<AnalyticsReport> findLargeCompletedReports(@Param("minFileSize") Long minFileSize);

    // Performance Monitoring Queries
    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.processingTime > :threshold ORDER BY ar.processingTime DESC")
    List<AnalyticsReport> findSlowReports(@Param("threshold") Long threshold);

    @Query("SELECT ar FROM AnalyticsReport ar WHERE ar.status = 'PROCESSING' AND ar.startedAt < :cutoffDate")
    List<AnalyticsReport> findStuckReports(@Param("cutoffDate") LocalDateTime cutoffDate);
} 