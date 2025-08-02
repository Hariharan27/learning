package com.inventory.inventoryservice.service;

import com.inventory.inventoryservice.entity.InventoryItem;
import com.inventory.inventoryservice.entity.InventoryStatus;
import com.inventory.inventoryservice.entity.Location;
import com.inventory.inventoryservice.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Inventory management operations.
 * Provides business logic for inventory tracking, stock management, and location-based operations.
 */
public interface InventoryService {

    // Basic CRUD Operations
    InventoryItem createInventoryItem(InventoryItem inventoryItem);
    InventoryItem updateInventoryItem(Long inventoryItemId, InventoryItem inventoryItem);
    void deleteInventoryItem(Long inventoryItemId);
    Optional<InventoryItem> getInventoryItemById(Long inventoryItemId);
    Optional<InventoryItem> getInventoryItemByProductAndLocation(Long productId, Long locationId);
    List<InventoryItem> getAllInventoryItems();
    Page<InventoryItem> getAllInventoryItems(Pageable pageable);

    // Stock Management Operations
    void updateStockLevel(Long inventoryItemId, Integer newQuantity);
    void addStock(Long inventoryItemId, Integer quantity, String reason);
    void removeStock(Long inventoryItemId, Integer quantity, String reason);
    void reserveStock(Long inventoryItemId, Integer quantity);
    void releaseReservedStock(Long inventoryItemId, Integer quantity);
    void transferStock(Long fromInventoryItemId, Long toInventoryItemId, Integer quantity, String reason);
    void adjustStock(Long inventoryItemId, Integer adjustment, String reason);
    void setMinimumStockLevel(Long inventoryItemId, Integer minimumLevel);
    void setMaximumStockLevel(Long inventoryItemId, Integer maximumLevel);

    // Status-based Operations
    List<InventoryItem> getInventoryItemsByStatus(InventoryStatus status);
    Page<InventoryItem> getInventoryItemsByStatus(InventoryStatus status, Pageable pageable);
    void updateInventoryStatus(Long inventoryItemId, InventoryStatus status);
    void activateInventoryItem(Long inventoryItemId);
    void deactivateInventoryItem(Long inventoryItemId);
    void quarantineInventoryItem(Long inventoryItemId, String reason);
    void markAsDamaged(Long inventoryItemId, String reason);
    void markAsExpired(Long inventoryItemId, String reason);

    // Product-based Operations
    List<InventoryItem> getInventoryItemsByProduct(Long productId);
    Page<InventoryItem> getInventoryItemsByProduct(Long productId, Pageable pageable);
    List<InventoryItem> getInventoryItemsByProductSku(String productSku);
    Integer getTotalStockByProduct(Long productId);
    Integer getAvailableStockByProduct(Long productId);
    Integer getReservedStockByProduct(Long productId);
    List<Object> getProductStockDistribution(Long productId);

    // Location-based Operations
    List<InventoryItem> getInventoryItemsByLocation(Long locationId);
    Page<InventoryItem> getInventoryItemsByLocation(Long locationId, Pageable pageable);
    List<InventoryItem> getInventoryItemsByLocationType(String locationType);
    List<InventoryItem> getInventoryItemsByLocationHierarchy(Long locationId);
    BigDecimal getTotalInventoryValueByLocation(Long locationId);
    Integer getTotalStockByLocation(Long locationId);
    List<Object> getLocationStockDistribution(Long locationId);

    // Search and Filter Operations
    List<InventoryItem> searchInventoryItemsByProductName(String productName);
    List<InventoryItem> searchInventoryItemsByLocationName(String locationName);
    Page<InventoryItem> searchInventoryItems(String searchTerm, Pageable pageable);
    List<InventoryItem> getInventoryItemsByStockRange(Integer minStock, Integer maxStock);
    List<InventoryItem> getInventoryItemsByValueRange(BigDecimal minValue, BigDecimal maxValue);
    Page<InventoryItem> searchInventoryItemsAdvanced(Long productId, Long locationId, 
                                                    InventoryStatus status, Integer minStock, 
                                                    Integer maxStock, BigDecimal minValue, 
                                                    BigDecimal maxValue, Pageable pageable);

    // Stock Level Operations
    List<InventoryItem> getLowStockItems(Integer threshold);
    List<InventoryItem> getOutOfStockItems();
    List<InventoryItem> getOverstockedItems(Integer threshold);
    List<InventoryItem> getItemsBelowMinimumStock();
    List<InventoryItem> getItemsAboveMaximumStock();
    List<InventoryItem> getItemsNeedingReorder();
    List<InventoryItem> getItemsWithExpiringStock(LocalDateTime expiryDate);

    // Transaction Operations
    void createInventoryTransaction(Long inventoryItemId, TransactionType transactionType, 
                                  Integer quantity, String reason, String reference);
    List<Object> getInventoryTransactions(Long inventoryItemId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getInventoryTransactionsByType(Long inventoryItemId, TransactionType transactionType);
    List<Object> getInventoryTransactionsByLocation(Long locationId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getInventoryTransactionsByProduct(Long productId, LocalDateTime startDate, LocalDateTime endDate);

    // Cost and Value Operations
    void updateUnitCost(Long inventoryItemId, BigDecimal newUnitCost);
    void updateAverageCost(Long inventoryItemId, BigDecimal newAverageCost);
    BigDecimal getTotalInventoryValue();
    BigDecimal getInventoryValueByLocation(Long locationId);
    BigDecimal getInventoryValueByProduct(Long productId);
    List<Object> getCostVarianceAnalysis(Long inventoryItemId);

    // Bulk Operations
    List<InventoryItem> createInventoryItems(List<InventoryItem> inventoryItems);
    void deleteInventoryItems(List<Long> inventoryItemIds);
    void updateStockLevels(List<Long> inventoryItemIds, Integer newQuantity);
    void updateInventoryStatuses(List<Long> inventoryItemIds, InventoryStatus status);
    void transferStockBulk(List<Long> fromInventoryItemIds, List<Long> toInventoryItemIds, 
                          List<Integer> quantities, String reason);

    // Analytics and Statistics Operations
    long getTotalInventoryItemCount();
    long getActiveInventoryItemCount();
    long getInactiveInventoryItemCount();
    long getInventoryItemsByStatusCount(InventoryStatus status);
    long getInventoryItemsByProductCount(Long productId);
    long getInventoryItemsByLocationCount(Long locationId);
    BigDecimal getAverageStockLevel();
    BigDecimal getAverageInventoryValue();
    List<Object> getInventoryCreationStats(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getInventoryStatusDistribution();
    List<Object> getInventoryValueDistribution();
    List<Object> getStockLevelDistribution();
    List<Object> getInventoryTurnoverStats(LocalDateTime startDate, LocalDateTime endDate);

    // Business Logic Operations
    boolean isInventoryItemActive(Long inventoryItemId);
    boolean isStockAvailable(Long inventoryItemId, Integer quantity);
    boolean canInventoryItemBeDeleted(Long inventoryItemId);
    boolean canStockBeTransferred(Long fromInventoryItemId, Long toInventoryItemId, Integer quantity);
    void validateInventoryData(InventoryItem inventoryItem);
    void checkInventoryPermissions(Long inventoryItemId, String operation);
    boolean canUserAccessInventory(Long inventoryItemId, String resourceType, Long resourceId);

    // Stock Movement Operations
    void moveStock(Long fromInventoryItemId, Long toInventoryItemId, Integer quantity, String reason);
    void allocateStock(Long inventoryItemId, Integer quantity, String orderReference);
    void deallocateStock(Long inventoryItemId, Integer quantity, String orderReference);
    void returnStock(Long inventoryItemId, Integer quantity, String reason);
    void scrapStock(Long inventoryItemId, Integer quantity, String reason);
    void cycleCount(Long inventoryItemId, Integer actualQuantity, String reason);

    // Audit and History Operations
    void logInventoryActivity(Long inventoryItemId, String action, String details, String userId);
    List<Object> getInventoryAuditLogs(Long inventoryItemId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getInventoryChangeHistory(Long inventoryItemId);
    List<Object> getStockMovementHistory(Long inventoryItemId);

    // Performance and Optimization Operations
    List<InventoryItem> getRecentlyAddedInventoryItems(int limit);
    List<InventoryItem> getMostMovedInventoryItems(int limit);
    List<InventoryItem> getInventoryItemsNeedingAttention();
    List<InventoryItem> getSlowMovingInventoryItems(int daysThreshold);
    List<InventoryItem> getFastMovingInventoryItems(int daysThreshold);
    void optimizeInventoryLevels();

    // Import/Export Operations
    List<InventoryItem> importInventoryFromCsv(String csvContent);
    String exportInventoryToCsv(List<Long> inventoryItemIds);
    List<InventoryItem> importInventoryFromJson(String jsonContent);
    String exportInventoryToJson(List<Long> inventoryItemIds);
    String exportInventoryReport(Long locationId, LocalDateTime startDate, LocalDateTime endDate);

    // Notification Operations
    void sendLowStockAlert(Long inventoryItemId, Integer currentStock, Integer threshold);
    void sendOutOfStockAlert(Long inventoryItemId);
    void sendOverstockAlert(Long inventoryItemId, Integer currentStock, Integer threshold);
    void sendStockMovementNotification(Long inventoryItemId, String movementType, Integer quantity);
    void sendInventoryStatusChangeNotification(Long inventoryItemId, InventoryStatus oldStatus, InventoryStatus newStatus);
    void sendExpiryAlert(Long inventoryItemId, LocalDateTime expiryDate);

    // Data Validation Operations
    boolean isValidStockLevel(Integer stockLevel);
    boolean isValidUnitCost(BigDecimal unitCost);
    boolean isValidLocation(Long locationId);
    boolean isValidProduct(Long productId);
    void validateStockLevel(Integer stockLevel);
    void validateUnitCost(BigDecimal unitCost);
    void validateLocation(Long locationId);
    void validateProduct(Long productId);

    // Health Check Operations
    boolean isServiceHealthy();
    long getDatabaseConnectionCount();
    double getAverageResponseTime();
    List<String> getServiceStatus();
    long getInventoryCacheSize();
    double getInventoryCacheHitRate();
    boolean isInventoryDataConsistent();
    List<String> getInventoryDataIssues();
    boolean isStockBalanced();
    List<String> getStockBalanceIssues();
} 