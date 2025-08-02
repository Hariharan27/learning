package com.inventory.analyticsservice.controller;

import com.inventory.analyticsservice.entity.AnalyticsEvent;
import com.inventory.analyticsservice.entity.AnalyticsReport;
import com.inventory.analyticsservice.entity.ReportStatus;
import com.inventory.analyticsservice.entity.ReportPriority;
import com.inventory.analyticsservice.entity.ReportAccessLevel;
import com.inventory.analyticsservice.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Controller for Analytics management operations.
 * Provides endpoints for analytics processing, reporting, and data insights.
 */
@RestController
@RequestMapping("/api/v1/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    // Basic CRUD Operations

    /**
     * Create a new analytics event
     */
    @PostMapping("/events")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('USER')")
    public ResponseEntity<Map<String, Object>> createAnalyticsEvent(@RequestBody AnalyticsEvent event) {
        try {
            AnalyticsEvent createdEvent = analyticsService.createAnalyticsEvent(event);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Analytics event created successfully");
            response.put("data", createdEvent);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create analytics event: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get analytics event by ID
     */
    @GetMapping("/events/{eventId}")
    public ResponseEntity<Map<String, Object>> getAnalyticsEventById(@PathVariable Long eventId) {
        try {
            Optional<AnalyticsEvent> event = analyticsService.getAnalyticsEventById(eventId);
            Map<String, Object> response = new HashMap<>();
            if (event.isPresent()) {
                response.put("success", true);
                response.put("data", event.get());
            } else {
                response.put("success", false);
                response.put("message", "Analytics event not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get analytics event: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all analytics events with pagination
     */
    @GetMapping("/events")
    public ResponseEntity<Map<String, Object>> getAllAnalyticsEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<AnalyticsEvent> events = analyticsService.getAllAnalyticsEvents(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", events.getContent());
            response.put("pagination", Map.of(
                "currentPage", events.getNumber(),
                "totalPages", events.getTotalPages(),
                "totalElements", events.getTotalElements(),
                "size", events.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get analytics events: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Create a new analytics report
     */
    @PostMapping("/reports")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> createAnalyticsReport(@RequestBody AnalyticsReport report) {
        try {
            AnalyticsReport createdReport = analyticsService.createAnalyticsReport(report);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Analytics report created successfully");
            response.put("data", createdReport);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create analytics report: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get analytics report by ID
     */
    @GetMapping("/reports/{reportId}")
    public ResponseEntity<Map<String, Object>> getAnalyticsReportById(@PathVariable Long reportId) {
        try {
            Optional<AnalyticsReport> report = analyticsService.getAnalyticsReportById(reportId);
            Map<String, Object> response = new HashMap<>();
            if (report.isPresent()) {
                response.put("success", true);
                response.put("data", report.get());
            } else {
                response.put("success", false);
                response.put("message", "Analytics report not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get analytics report: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all analytics reports with pagination
     */
    @GetMapping("/reports")
    public ResponseEntity<Map<String, Object>> getAllAnalyticsReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<AnalyticsReport> reports = analyticsService.getAllAnalyticsReports(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", reports.getContent());
            response.put("pagination", Map.of(
                "currentPage", reports.getNumber(),
                "totalPages", reports.getTotalPages(),
                "totalElements", reports.getTotalElements(),
                "size", reports.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get analytics reports: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Event Tracking Operations

    /**
     * Track user event
     */
    @PostMapping("/events/track/user")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('USER')")
    public ResponseEntity<Map<String, Object>> trackUserEvent(
            @RequestBody Map<String, Object> eventRequest) {
        try {
            Long userId = Long.valueOf(eventRequest.get("userId").toString());
            String eventType = (String) eventRequest.get("eventType");
            String eventData = (String) eventRequest.get("eventData");
            
            analyticsService.trackUserEvent(userId, eventType, eventData);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User event tracked successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to track user event: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Track product event
     */
    @PostMapping("/events/track/product")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> trackProductEvent(
            @RequestBody Map<String, Object> eventRequest) {
        try {
            Long productId = Long.valueOf(eventRequest.get("productId").toString());
            String eventType = (String) eventRequest.get("eventType");
            String eventData = (String) eventRequest.get("eventData");
            
            analyticsService.trackProductEvent(productId, eventType, eventData);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Product event tracked successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to track product event: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Track order event
     */
    @PostMapping("/events/track/order")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> trackOrderEvent(
            @RequestBody Map<String, Object> eventRequest) {
        try {
            Long orderId = Long.valueOf(eventRequest.get("orderId").toString());
            String eventType = (String) eventRequest.get("eventType");
            String eventData = (String) eventRequest.get("eventData");
            
            analyticsService.trackOrderEvent(orderId, eventType, eventData);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order event tracked successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to track order event: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Track page view
     */
    @PostMapping("/events/track/pageview")
    public ResponseEntity<Map<String, Object>> trackPageView(
            @RequestBody Map<String, String> pageViewRequest) {
        try {
            String pageUrl = pageViewRequest.get("pageUrl");
            String userId = pageViewRequest.get("userId");
            String sessionId = pageViewRequest.get("sessionId");
            
            analyticsService.trackPageView(pageUrl, userId, sessionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Page view tracked successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to track page view: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Business Intelligence Operations

    /**
     * Get sales analytics
     */
    @GetMapping("/business-intelligence/sales")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getSalesAnalytics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            Map<String, Object> analytics = analyticsService.getSalesAnalytics(start, end);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", analytics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get sales analytics: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get inventory analytics
     */
    @GetMapping("/business-intelligence/inventory")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getInventoryAnalytics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            Map<String, Object> analytics = analyticsService.getInventoryAnalytics(start, end);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", analytics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory analytics: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get customer analytics
     */
    @GetMapping("/business-intelligence/customers")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getCustomerAnalytics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            Map<String, Object> analytics = analyticsService.getCustomerAnalytics(start, end);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", analytics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get customer analytics: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Dashboard Operations

    /**
     * Get executive dashboard
     */
    @GetMapping("/dashboards/executive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getExecutiveDashboard() {
        try {
            Map<String, Object> dashboard = analyticsService.getExecutiveDashboard();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", dashboard);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get executive dashboard: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get inventory dashboard
     */
    @GetMapping("/dashboards/inventory")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getInventoryDashboard() {
        try {
            Map<String, Object> dashboard = analyticsService.getInventoryDashboard();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", dashboard);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory dashboard: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get sales dashboard
     */
    @GetMapping("/dashboards/sales")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getSalesDashboard() {
        try {
            Map<String, Object> dashboard = analyticsService.getSalesDashboard();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", dashboard);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get sales dashboard: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // KPI Operations

    /**
     * Get sales KPIs
     */
    @GetMapping("/kpis/sales")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getSalesKPIs(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            Map<String, Object> kpis = analyticsService.getSalesKPIs(start, end);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", kpis);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get sales KPIs: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get inventory KPIs
     */
    @GetMapping("/kpis/inventory")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getInventoryKPIs(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            Map<String, Object> kpis = analyticsService.getInventoryKPIs(start, end);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", kpis);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory KPIs: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Trend Analysis Operations

    /**
     * Get sales trends
     */
    @GetMapping("/trends/sales")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getSalesTrends(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "daily") String granularity) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            List<Object> trends = analyticsService.getSalesTrends(start, end, granularity);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", trends);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get sales trends: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get inventory trends
     */
    @GetMapping("/trends/inventory")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getInventoryTrends(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "daily") String granularity) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            List<Object> trends = analyticsService.getInventoryTrends(start, end, granularity);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", trends);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory trends: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Predictive Analytics Operations

    /**
     * Predict sales forecast
     */
    @GetMapping("/predictions/sales-forecast")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> predictSalesForecast(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now();
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now().plusDays(30);
            
            Map<String, Object> forecast = analyticsService.predictSalesForecast(start, end);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", forecast);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to predict sales forecast: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Predict inventory demand
     */
    @GetMapping("/predictions/inventory-demand/{productId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> predictInventoryDemand(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "30") int daysAhead) {
        try {
            Map<String, Object> prediction = analyticsService.predictInventoryDemand(productId, daysAhead);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", prediction);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to predict inventory demand: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Real-time Analytics Operations

    /**
     * Get real-time sales metrics
     */
    @GetMapping("/realtime/sales")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getRealTimeSalesMetrics() {
        try {
            Map<String, Object> metrics = analyticsService.getRealTimeSalesMetrics();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", metrics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get real-time sales metrics: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get real-time inventory metrics
     */
    @GetMapping("/realtime/inventory")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getRealTimeInventoryMetrics() {
        try {
            Map<String, Object> metrics = analyticsService.getRealTimeInventoryMetrics();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", metrics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get real-time inventory metrics: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Data Export Operations

    /**
     * Export analytics data
     */
    @GetMapping("/export/{dataType}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> exportAnalyticsData(
            @PathVariable String dataType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "json") String format) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            String exportedData = analyticsService.exportAnalyticsData(dataType, start, end, format);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", exportedData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to export analytics data: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Search Operations

    /**
     * Search analytics events
     */
    @GetMapping("/events/search")
    public ResponseEntity<Map<String, Object>> searchAnalyticsEvents(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<AnalyticsEvent> events = analyticsService.searchAnalyticsEvents(searchTerm, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", events.getContent());
            response.put("pagination", Map.of(
                "currentPage", events.getNumber(),
                "totalPages", events.getTotalPages(),
                "totalElements", events.getTotalElements(),
                "size", events.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to search analytics events: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Search analytics reports
     */
    @GetMapping("/reports/search")
    public ResponseEntity<Map<String, Object>> searchAnalyticsReports(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<AnalyticsReport> reports = analyticsService.searchAnalyticsReports(searchTerm, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", reports.getContent());
            response.put("pagination", Map.of(
                "currentPage", reports.getNumber(),
                "totalPages", reports.getTotalPages(),
                "totalElements", reports.getTotalElements(),
                "size", reports.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to search analytics reports: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Statistics Operations

    /**
     * Get analytics statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getAnalyticsStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalEvents", analyticsService.getTotalAnalyticsEventCount());
            statistics.put("totalReports", analyticsService.getTotalAnalyticsReportCount());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", statistics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get analytics statistics: " + e.getMessage());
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
            health.put("status", analyticsService.isServiceHealthy() ? "HEALTHY" : "UNHEALTHY");
            health.put("serviceStatus", analyticsService.getServiceStatus());
            health.put("dataConsistent", analyticsService.isAnalyticsDataConsistent());
            health.put("dataIssues", analyticsService.getAnalyticsDataIssues());
            health.put("queriesOptimized", analyticsService.areAnalyticsQueriesOptimized());
            health.put("queryIssues", analyticsService.getAnalyticsQueryIssues());
            health.put("realTimeProcessingHealthy", analyticsService.isRealTimeProcessingHealthy());
            health.put("realTimeProcessingIssues", analyticsService.getRealTimeProcessingIssues());
            health.put("dataPipelineHealthy", analyticsService.isDataPipelineHealthy());
            health.put("dataPipelineIssues", analyticsService.getDataPipelineIssues());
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