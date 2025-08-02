package com.inventory.inventoryservice.controller;

import com.inventory.inventoryservice.entity.InventoryItem;
import com.inventory.inventoryservice.entity.InventoryStatus;
import com.inventory.inventoryservice.entity.TransactionType;
import com.inventory.inventoryservice.service.InventoryService;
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
 * REST Controller for Inventory management operations.
 * Provides endpoints for inventory CRUD operations, stock management, and tracking.
 */
@RestController
@RequestMapping("/api/v1/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    // Basic CRUD Operations

    /**
     * Create a new inventory item
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> createInventoryItem(@RequestBody InventoryItem inventoryItem) {
        try {
            InventoryItem createdItem = inventoryService.createInventoryItem(inventoryItem);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Inventory item created successfully");
            response.put("data", createdItem);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create inventory item: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get inventory item by ID
     */
    @GetMapping("/{inventoryItemId}")
    public ResponseEntity<Map<String, Object>> getInventoryItemById(@PathVariable Long inventoryItemId) {
        try {
            Optional<InventoryItem> item = inventoryService.getInventoryItemById(inventoryItemId);
            Map<String, Object> response = new HashMap<>();
            if (item.isPresent()) {
                response.put("success", true);
                response.put("data", item.get());
            } else {
                response.put("success", false);
                response.put("message", "Inventory item not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory item: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get inventory item by product and location
     */
    @GetMapping("/product/{productId}/location/{locationId}")
    public ResponseEntity<Map<String, Object>> getInventoryItemByProductAndLocation(
            @PathVariable Long productId, @PathVariable Long locationId) {
        try {
            Optional<InventoryItem> item = inventoryService.getInventoryItemByProductAndLocation(productId, locationId);
            Map<String, Object> response = new HashMap<>();
            if (item.isPresent()) {
                response.put("success", true);
                response.put("data", item.get());
            } else {
                response.put("success", false);
                response.put("message", "Inventory item not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory item: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update inventory item
     */
    @PutMapping("/{inventoryItemId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateInventoryItem(@PathVariable Long inventoryItemId, @RequestBody InventoryItem inventoryItem) {
        try {
            InventoryItem updatedItem = inventoryService.updateInventoryItem(inventoryItemId, inventoryItem);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Inventory item updated successfully");
            response.put("data", updatedItem);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update inventory item: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Delete inventory item
     */
    @DeleteMapping("/{inventoryItemId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteInventoryItem(@PathVariable Long inventoryItemId) {
        try {
            inventoryService.deleteInventoryItem(inventoryItemId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Inventory item deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete inventory item: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all inventory items with pagination
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllInventoryItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<InventoryItem> items = inventoryService.getAllInventoryItems(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", items.getContent());
            response.put("pagination", Map.of(
                "currentPage", items.getNumber(),
                "totalPages", items.getTotalPages(),
                "totalElements", items.getTotalElements(),
                "size", items.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory items: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Stock Management Operations

    /**
     * Update stock level
     */
    @PutMapping("/{inventoryItemId}/stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateStockLevel(
            @PathVariable Long inventoryItemId, 
            @RequestBody Map<String, Object> stockRequest) {
        try {
            Integer newQuantity = (Integer) stockRequest.get("quantity");
            inventoryService.updateStockLevel(inventoryItemId, newQuantity);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock level updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update stock level: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Add stock
     */
    @PostMapping("/{inventoryItemId}/add-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> addStock(
            @PathVariable Long inventoryItemId,
            @RequestBody Map<String, Object> stockRequest) {
        try {
            Integer quantity = (Integer) stockRequest.get("quantity");
            String reason = (String) stockRequest.get("reason");
            inventoryService.addStock(inventoryItemId, quantity, reason);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock added successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to add stock: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Remove stock
     */
    @PostMapping("/{inventoryItemId}/remove-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> removeStock(
            @PathVariable Long inventoryItemId,
            @RequestBody Map<String, Object> stockRequest) {
        try {
            Integer quantity = (Integer) stockRequest.get("quantity");
            String reason = (String) stockRequest.get("reason");
            inventoryService.removeStock(inventoryItemId, quantity, reason);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock removed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to remove stock: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Transfer stock
     */
    @PostMapping("/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> transferStock(
            @RequestBody Map<String, Object> transferRequest) {
        try {
            Long fromInventoryItemId = Long.valueOf(transferRequest.get("fromInventoryItemId").toString());
            Long toInventoryItemId = Long.valueOf(transferRequest.get("toInventoryItemId").toString());
            Integer quantity = (Integer) transferRequest.get("quantity");
            String reason = (String) transferRequest.get("reason");
            
            inventoryService.transferStock(fromInventoryItemId, toInventoryItemId, quantity, reason);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Stock transferred successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to transfer stock: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Status-based Operations

    /**
     * Get inventory items by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getInventoryItemsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            InventoryStatus inventoryStatus = InventoryStatus.valueOf(status.toUpperCase());
            Pageable pageable = PageRequest.of(page, size);
            Page<InventoryItem> items = inventoryService.getInventoryItemsByStatus(inventoryStatus, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", items.getContent());
            response.put("pagination", Map.of(
                "currentPage", items.getNumber(),
                "totalPages", items.getTotalPages(),
                "totalElements", items.getTotalElements(),
                "size", items.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory items by status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update inventory status
     */
    @PutMapping("/{inventoryItemId}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateInventoryStatus(
            @PathVariable Long inventoryItemId, 
            @RequestBody Map<String, String> statusRequest) {
        try {
            String status = statusRequest.get("status");
            InventoryStatus inventoryStatus = InventoryStatus.valueOf(status.toUpperCase());
            inventoryService.updateInventoryStatus(inventoryItemId, inventoryStatus);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Inventory status updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update inventory status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Product-based Operations

    /**
     * Get inventory items by product
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<Map<String, Object>> getInventoryItemsByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<InventoryItem> items = inventoryService.getInventoryItemsByProduct(productId, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", items.getContent());
            response.put("pagination", Map.of(
                "currentPage", items.getNumber(),
                "totalPages", items.getTotalPages(),
                "totalElements", items.getTotalElements(),
                "size", items.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory items by product: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get total stock by product
     */
    @GetMapping("/product/{productId}/total-stock")
    public ResponseEntity<Map<String, Object>> getTotalStockByProduct(@PathVariable Long productId) {
        try {
            Integer totalStock = inventoryService.getTotalStockByProduct(productId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Map.of("productId", productId, "totalStock", totalStock));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get total stock: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get available stock by product
     */
    @GetMapping("/product/{productId}/available-stock")
    public ResponseEntity<Map<String, Object>> getAvailableStockByProduct(@PathVariable Long productId) {
        try {
            Integer availableStock = inventoryService.getAvailableStockByProduct(productId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Map.of("productId", productId, "availableStock", availableStock));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get available stock: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Location-based Operations

    /**
     * Get inventory items by location
     */
    @GetMapping("/location/{locationId}")
    public ResponseEntity<Map<String, Object>> getInventoryItemsByLocation(
            @PathVariable Long locationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<InventoryItem> items = inventoryService.getInventoryItemsByLocation(locationId, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", items.getContent());
            response.put("pagination", Map.of(
                "currentPage", items.getNumber(),
                "totalPages", items.getTotalPages(),
                "totalElements", items.getTotalElements(),
                "size", items.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory items by location: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get total inventory value by location
     */
    @GetMapping("/location/{locationId}/total-value")
    public ResponseEntity<Map<String, Object>> getTotalInventoryValueByLocation(@PathVariable Long locationId) {
        try {
            BigDecimal totalValue = inventoryService.getTotalInventoryValueByLocation(locationId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Map.of("locationId", locationId, "totalValue", totalValue));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get total inventory value: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Stock Level Operations

    /**
     * Get low stock items
     */
    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getLowStockItems(
            @RequestParam(defaultValue = "10") int threshold) {
        try {
            List<InventoryItem> items = inventoryService.getLowStockItems(threshold);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", items);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get low stock items: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get out of stock items
     */
    @GetMapping("/out-of-stock")
    public ResponseEntity<Map<String, Object>> getOutOfStockItems() {
        try {
            List<InventoryItem> items = inventoryService.getOutOfStockItems();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", items);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get out of stock items: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get overstocked items
     */
    @GetMapping("/overstocked")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getOverstockedItems(
            @RequestParam(defaultValue = "100") int threshold) {
        try {
            List<InventoryItem> items = inventoryService.getOverstockedItems(threshold);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", items);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get overstocked items: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Transaction Operations

    /**
     * Create inventory transaction
     */
    @PostMapping("/{inventoryItemId}/transactions")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> createInventoryTransaction(
            @PathVariable Long inventoryItemId,
            @RequestBody Map<String, Object> transactionRequest) {
        try {
            String transactionTypeStr = (String) transactionRequest.get("transactionType");
            TransactionType transactionType = TransactionType.valueOf(transactionTypeStr.toUpperCase());
            Integer quantity = (Integer) transactionRequest.get("quantity");
            String reason = (String) transactionRequest.get("reason");
            String reference = (String) transactionRequest.get("reference");
            
            inventoryService.createInventoryTransaction(inventoryItemId, transactionType, quantity, reason, reference);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Inventory transaction created successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create inventory transaction: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get inventory transactions
     */
    @GetMapping("/{inventoryItemId}/transactions")
    public ResponseEntity<Map<String, Object>> getInventoryTransactions(
            @PathVariable Long inventoryItemId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(30);
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : LocalDateTime.now();
            
            List<Object> transactions = inventoryService.getInventoryTransactions(inventoryItemId, start, end);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", transactions);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inventory transactions: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Statistics Operations

    /**
     * Get inventory statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getInventoryStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalInventoryItems", inventoryService.getTotalInventoryItemCount());
            statistics.put("activeInventoryItems", inventoryService.getActiveInventoryItemCount());
            statistics.put("inactiveInventoryItems", inventoryService.getInactiveInventoryItemCount());
            statistics.put("totalInventoryValue", inventoryService.getTotalInventoryValue());
            statistics.put("averageStockLevel", inventoryService.getAverageStockLevel());
            statistics.put("averageInventoryValue", inventoryService.getAverageInventoryValue());
            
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
     * Search inventory items
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchInventoryItems(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<InventoryItem> items = inventoryService.searchInventoryItems(searchTerm, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", items.getContent());
            response.put("pagination", Map.of(
                "currentPage", items.getNumber(),
                "totalPages", items.getTotalPages(),
                "totalElements", items.getTotalElements(),
                "size", items.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to search inventory items: " + e.getMessage());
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
            health.put("status", inventoryService.isServiceHealthy() ? "HEALTHY" : "UNHEALTHY");
            health.put("serviceStatus", inventoryService.getServiceStatus());
            health.put("dataConsistent", inventoryService.isInventoryDataConsistent());
            health.put("dataIssues", inventoryService.getInventoryDataIssues());
            health.put("stockBalanced", inventoryService.isStockBalanced());
            health.put("stockBalanceIssues", inventoryService.getStockBalanceIssues());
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