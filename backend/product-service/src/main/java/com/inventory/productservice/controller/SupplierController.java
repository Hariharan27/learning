package com.inventory.productservice.controller;

import com.inventory.productservice.entity.Supplier;
import com.inventory.productservice.entity.SupplierStatus;
import com.inventory.productservice.service.SupplierService;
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
 * REST Controller for Supplier management operations.
 * Provides endpoints for supplier CRUD operations, performance tracking, and relationship management.
 */
@RestController
@RequestMapping("/api/v1/suppliers")
@CrossOrigin(origins = "*")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    // Basic CRUD Operations

    /**
     * Create a new supplier
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> createSupplier(@RequestBody Supplier supplier) {
        try {
            Supplier createdSupplier = supplierService.createSupplier(supplier);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier created successfully");
            response.put("data", createdSupplier);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get supplier by ID
     */
    @GetMapping("/{supplierId}")
    public ResponseEntity<Map<String, Object>> getSupplierById(@PathVariable Long supplierId) {
        try {
            Optional<Supplier> supplier = supplierService.getSupplierById(supplierId);
            Map<String, Object> response = new HashMap<>();
            if (supplier.isPresent()) {
                response.put("success", true);
                response.put("data", supplier.get());
            } else {
                response.put("success", false);
                response.put("message", "Supplier not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get supplier by name
     */
    @GetMapping("/name/{supplierName}")
    public ResponseEntity<Map<String, Object>> getSupplierByName(@PathVariable String supplierName) {
        try {
            Optional<Supplier> supplier = supplierService.getSupplierByName(supplierName);
            Map<String, Object> response = new HashMap<>();
            if (supplier.isPresent()) {
                response.put("success", true);
                response.put("data", supplier.get());
            } else {
                response.put("success", false);
                response.put("message", "Supplier not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get supplier by code
     */
    @GetMapping("/code/{supplierCode}")
    public ResponseEntity<Map<String, Object>> getSupplierByCode(@PathVariable String supplierCode) {
        try {
            Optional<Supplier> supplier = supplierService.getSupplierByCode(supplierCode);
            Map<String, Object> response = new HashMap<>();
            if (supplier.isPresent()) {
                response.put("success", true);
                response.put("data", supplier.get());
            } else {
                response.put("success", false);
                response.put("message", "Supplier not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update supplier
     */
    @PutMapping("/{supplierId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateSupplier(@PathVariable Long supplierId, @RequestBody Supplier supplier) {
        try {
            Supplier updatedSupplier = supplierService.updateSupplier(supplierId, supplier);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier updated successfully");
            response.put("data", updatedSupplier);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Delete supplier
     */
    @DeleteMapping("/{supplierId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteSupplier(@PathVariable Long supplierId) {
        try {
            supplierService.deleteSupplier(supplierId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all suppliers with pagination
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllSuppliers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Supplier> suppliers = supplierService.getAllSuppliers(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", suppliers.getContent());
            response.put("pagination", Map.of(
                "currentPage", suppliers.getNumber(),
                "totalPages", suppliers.getTotalPages(),
                "totalElements", suppliers.getTotalElements(),
                "size", suppliers.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get suppliers: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Status-based Operations

    /**
     * Get suppliers by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getSuppliersByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            SupplierStatus supplierStatus = SupplierStatus.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size);
            Page<Supplier> suppliers = supplierService.getSuppliersByStatus(supplierStatus, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", suppliers.getContent());
            response.put("pagination", Map.of(
                "currentPage", suppliers.getNumber(),
                "totalPages", suppliers.getTotalPages(),
                "totalElements", suppliers.getTotalElements(),
                "size", suppliers.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get suppliers by status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update supplier status
     */
    @PutMapping("/{supplierId}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateSupplierStatus(
            @PathVariable Long supplierId, 
            @RequestBody Map<String, String> statusRequest) {
        try {
            String status = statusRequest.get("status");
            SupplierStatus supplierStatus = SupplierStatus.valueOf(status.toUpperCase());
            supplierService.updateSupplierStatus(supplierId, supplierStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier status updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update supplier status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Activate supplier
     */
    @PutMapping("/{supplierId}/activate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> activateSupplier(@PathVariable Long supplierId) {
        try {
            supplierService.activateSupplier(supplierId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier activated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to activate supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Deactivate supplier
     */
    @PutMapping("/{supplierId}/deactivate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> deactivateSupplier(@PathVariable Long supplierId) {
        try {
            supplierService.deactivateSupplier(supplierId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier deactivated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to deactivate supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Suspend supplier
     */
    @PutMapping("/{supplierId}/suspend")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> suspendSupplier(@PathVariable Long supplierId) {
        try {
            supplierService.suspendSupplier(supplierId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier suspended successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to suspend supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Blacklist supplier
     */
    @PutMapping("/{supplierId}/blacklist")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> blacklistSupplier(@PathVariable Long supplierId) {
        try {
            supplierService.blacklistSupplier(supplierId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier blacklisted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to blacklist supplier: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Search and Filter Operations

    /**
     * Search suppliers
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchSuppliers(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Supplier> suppliers = supplierService.searchSuppliers(searchTerm, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", suppliers.getContent());
            response.put("pagination", Map.of(
                "currentPage", suppliers.getNumber(),
                "totalPages", suppliers.getTotalPages(),
                "totalElements", suppliers.getTotalElements(),
                "size", suppliers.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to search suppliers: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get suppliers by location
     */
    @GetMapping("/location")
    public ResponseEntity<Map<String, Object>> getSuppliersByLocation(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String country) {
        try {
            List<Supplier> suppliers = supplierService.getSuppliersByLocation(city, state, country);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", suppliers);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get suppliers by location: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get suppliers by rating range
     */
    @GetMapping("/rating-range")
    public ResponseEntity<Map<String, Object>> getSuppliersByRatingRange(
            @RequestParam BigDecimal minRating,
            @RequestParam BigDecimal maxRating) {
        try {
            List<Supplier> suppliers = supplierService.getSuppliersByRatingRange(minRating, maxRating);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", suppliers);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get suppliers by rating range: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Performance and Rating Operations

    /**
     * Update supplier rating
     */
    @PutMapping("/{supplierId}/rating")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateSupplierRating(
            @PathVariable Long supplierId, 
            @RequestBody Map<String, BigDecimal> ratingRequest) {
        try {
            BigDecimal newRating = ratingRequest.get("rating");
            supplierService.updateSupplierRating(supplierId, newRating);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier rating updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update supplier rating: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Add supplier review
     */
    @PostMapping("/{supplierId}/reviews")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> addSupplierReview(
            @PathVariable Long supplierId,
            @RequestBody Map<String, Object> reviewRequest) {
        try {
            BigDecimal rating = new BigDecimal(reviewRequest.get("rating").toString());
            String review = (String) reviewRequest.get("review");
            String reviewerId = (String) reviewRequest.get("reviewerId");
            
            supplierService.addSupplierReview(supplierId, rating, review, reviewerId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier review added successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to add supplier review: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get supplier reviews
     */
    @GetMapping("/{supplierId}/reviews")
    public ResponseEntity<Map<String, Object>> getSupplierReviews(@PathVariable Long supplierId) {
        try {
            List<Object> reviews = supplierService.getSupplierReviews(supplierId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", reviews);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get supplier reviews: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get top rated suppliers
     */
    @GetMapping("/top-rated")
    public ResponseEntity<Map<String, Object>> getTopRatedSuppliers(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Supplier> suppliers = supplierService.getTopRatedSuppliers(limit);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", suppliers);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get top rated suppliers: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Product-related Operations

    /**
     * Get product count by supplier
     */
    @GetMapping("/{supplierId}/product-count")
    public ResponseEntity<Map<String, Object>> getProductCountBySupplier(@PathVariable Long supplierId) {
        try {
            long count = supplierService.getProductCountBySupplier(supplierId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Map.of("supplierId", supplierId, "productCount", count));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get product count: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get suppliers with products
     */
    @GetMapping("/with-products")
    public ResponseEntity<Map<String, Object>> getSuppliersWithProducts() {
        try {
            List<Supplier> suppliers = supplierService.getSuppliersWithProducts();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", suppliers);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get suppliers with products: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get suppliers without products
     */
    @GetMapping("/without-products")
    public ResponseEntity<Map<String, Object>> getSuppliersWithoutProducts() {
        try {
            List<Supplier> suppliers = supplierService.getSuppliersWithoutProducts();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", suppliers);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get suppliers without products: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Statistics Operations

    /**
     * Get supplier statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getSupplierStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalSuppliers", supplierService.getTotalSupplierCount());
            statistics.put("activeSuppliers", supplierService.getActiveSupplierCount());
            statistics.put("inactiveSuppliers", supplierService.getInactiveSupplierCount());
            statistics.put("suspendedSuppliers", supplierService.getSuspendedSupplierCount());
            statistics.put("blacklistedSuppliers", supplierService.getBlacklistedSupplierCount());
            statistics.put("averageRating", supplierService.getAverageSupplierRating());
            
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

    // Performance Monitoring Operations

    /**
     * Check if supplier is performing well
     */
    @GetMapping("/{supplierId}/performance")
    public ResponseEntity<Map<String, Object>> getSupplierPerformance(@PathVariable Long supplierId) {
        try {
            boolean isPerformingWell = supplierService.isSupplierPerformingWell(supplierId);
            boolean isMeetingDeadlines = supplierService.isSupplierMeetingDeadlines(supplierId);
            boolean isQualityAcceptable = supplierService.isSupplierQualityAcceptable(supplierId);
            List<String> issues = supplierService.getSupplierPerformanceIssues(supplierId);
            
            Map<String, Object> performance = new HashMap<>();
            performance.put("isPerformingWell", isPerformingWell);
            performance.put("isMeetingDeadlines", isMeetingDeadlines);
            performance.put("isQualityAcceptable", isQualityAcceptable);
            performance.put("issues", issues);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", performance);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get supplier performance: " + e.getMessage());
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
            health.put("status", supplierService.isServiceHealthy() ? "HEALTHY" : "UNHEALTHY");
            health.put("serviceStatus", supplierService.getServiceStatus());
            health.put("dataConsistent", supplierService.isSupplierDataConsistent());
            health.put("dataIssues", supplierService.getSupplierDataIssues());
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