package com.inventory.inventoryservice.repository;

import com.inventory.inventoryservice.entity.InventoryItem;
import com.inventory.inventoryservice.entity.InventoryStatus;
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
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    // Basic CRUD operations
    Optional<InventoryItem> findByProductIdAndLocationId(Long productId, Long locationId);
    List<InventoryItem> findByProductId(Long productId);
    List<InventoryItem> findByLocationId(Long locationId);

    // Search operations
    @Query("SELECT ii FROM InventoryItem ii WHERE " +
           "(:productId IS NULL OR ii.productId = :productId) AND " +
           "(:locationId IS NULL OR ii.location.id = :locationId) AND " +
           "(:status IS NULL OR ii.status = :status) AND " +
           "(:minQuantity IS NULL OR ii.availableQuantity >= :minQuantity) AND " +
           "(:maxQuantity IS NULL OR ii.availableQuantity <= :maxQuantity)")
    Page<InventoryItem> findInventoryItemsByCriteria(
            @Param("productId") Long productId,
            @Param("locationId") Long locationId,
            @Param("status") InventoryStatus status,
            @Param("minQuantity") Integer minQuantity,
            @Param("maxQuantity") Integer maxQuantity,
            Pageable pageable
    );

    // Stock level queries
    List<InventoryItem> findByAvailableQuantityLessThanEqual(Integer quantity);
    List<InventoryItem> findByAvailableQuantityGreaterThan(Integer quantity);
    List<InventoryItem> findByAvailableQuantityBetween(Integer minQuantity, Integer maxQuantity);

    // Low stock queries
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.minimumStockLevel IS NOT NULL AND ii.availableQuantity <= ii.minimumStockLevel")
    List<InventoryItem> findLowStockItems();

    @Query("SELECT ii FROM InventoryItem ii WHERE ii.reorderPoint IS NOT NULL AND ii.availableQuantity <= ii.reorderPoint")
    List<InventoryItem> findItemsNeedingReorder();

    // Out of stock queries
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.availableQuantity = 0")
    List<InventoryItem> findOutOfStockItems();

    @Query("SELECT ii FROM InventoryItem ii WHERE ii.availableQuantity = 0 AND ii.status = 'ACTIVE'")
    List<InventoryItem> findActiveOutOfStockItems();

    // Overstocked queries
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.maximumStockLevel IS NOT NULL AND ii.quantity > ii.maximumStockLevel")
    List<InventoryItem> findOverstockedItems();

    // Status-based queries
    List<InventoryItem> findByStatus(InventoryStatus status);
    List<InventoryItem> findByStatusAndLocationId(InventoryStatus status, Long locationId);
    long countByStatus(InventoryStatus status);

    // Location-based queries
    List<InventoryItem> findByLocationIdAndStatus(Long locationId, InventoryStatus status);
    long countByLocationId(Long locationId);

    // Product-based queries
    List<InventoryItem> findByProductIdAndStatus(Long productId, InventoryStatus status);
    long countByProductId(Long productId);

    // Value-based queries
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.totalValue >= :minValue")
    List<InventoryItem> findByTotalValueGreaterThanEqual(@Param("minValue") BigDecimal minValue);

    @Query("SELECT ii FROM InventoryItem ii WHERE ii.totalValue BETWEEN :minValue AND :maxValue")
    List<InventoryItem> findByTotalValueBetween(@Param("minValue") BigDecimal minValue, @Param("maxValue") BigDecimal maxValue);

    // Statistics queries
    @Query("SELECT COUNT(ii) FROM InventoryItem ii WHERE ii.createdAt >= :startDate AND ii.createdAt < :endDate")
    long countInventoryItemsCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT ii.status, COUNT(ii) FROM InventoryItem ii GROUP BY ii.status")
    List<Object[]> countInventoryItemsByStatus();

    @Query("SELECT ii.location.id, COUNT(ii) FROM InventoryItem ii GROUP BY ii.location.id")
    List<Object[]> countInventoryItemsByLocation();

    @Query("SELECT ii.productId, COUNT(ii) FROM InventoryItem ii GROUP BY ii.productId")
    List<Object[]> countInventoryItemsByProduct();

    // Value statistics
    @Query("SELECT SUM(ii.totalValue) FROM InventoryItem ii WHERE ii.status = 'ACTIVE'")
    BigDecimal getTotalInventoryValue();

    @Query("SELECT AVG(ii.totalValue) FROM InventoryItem ii WHERE ii.status = 'ACTIVE'")
    BigDecimal getAverageInventoryValue();

    @Query("SELECT MIN(ii.totalValue) FROM InventoryItem ii WHERE ii.status = 'ACTIVE'")
    BigDecimal getMinInventoryValue();

    @Query("SELECT MAX(ii.totalValue) FROM InventoryItem ii WHERE ii.status = 'ACTIVE'")
    BigDecimal getMaxInventoryValue();

    // Performance queries
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.lastRestockedAt >= :since ORDER BY ii.lastRestockedAt DESC")
    List<InventoryItem> findRecentlyRestockedItems(@Param("since") LocalDateTime since);

    @Query("SELECT ii FROM InventoryItem ii WHERE ii.lastAuditAt IS NULL OR ii.lastAuditAt < :since ORDER BY ii.lastAuditAt ASC")
    List<InventoryItem> findItemsNeedingAudit(@Param("since") LocalDateTime since);

    // Bulk operations
    @Query("UPDATE InventoryItem ii SET ii.status = :status WHERE ii.id IN :itemIds")
    void updateStatusByIds(@Param("itemIds") List<Long> itemIds, @Param("status") InventoryStatus status);

    @Query("UPDATE InventoryItem ii SET ii.minimumStockLevel = :minimumStockLevel WHERE ii.id IN :itemIds")
    void updateMinimumStockLevelByIds(@Param("itemIds") List<Long> itemIds, @Param("minimumStockLevel") Integer minimumStockLevel);

    @Query("UPDATE InventoryItem ii SET ii.reorderPoint = :reorderPoint WHERE ii.id IN :itemIds")
    void updateReorderPointByIds(@Param("itemIds") List<Long> itemIds, @Param("reorderPoint") Integer reorderPoint);

    // Existence checks
    boolean existsByProductIdAndLocationId(Long productId, Long locationId);

    // Reserved stock queries
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.reservedQuantity > 0")
    List<InventoryItem> findItemsWithReservedStock();

    @Query("SELECT ii FROM InventoryItem ii WHERE ii.reservedQuantity > 0 AND ii.location.id = :locationId")
    List<InventoryItem> findItemsWithReservedStockByLocation(@Param("locationId") Long locationId);

    // Stock movement queries
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.availableQuantity > 0 ORDER BY ii.availableQuantity DESC LIMIT :limit")
    List<InventoryItem> findTopStockedItems(@Param("limit") int limit);

    @Query("SELECT ii FROM InventoryItem ii WHERE ii.availableQuantity > 0 ORDER BY ii.availableQuantity ASC LIMIT :limit")
    List<InventoryItem> findLowestStockedItems(@Param("limit") int limit);

    // Cost-based queries
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.unitCost >= :minCost")
    List<InventoryItem> findByUnitCostGreaterThanEqual(@Param("minCost") BigDecimal minCost);

    @Query("SELECT ii FROM InventoryItem ii WHERE ii.unitCost BETWEEN :minCost AND :maxCost")
    List<InventoryItem> findByUnitCostBetween(@Param("minCost") BigDecimal minCost, @Param("maxCost") BigDecimal maxCost);

    // Recent inventory items
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.status = 'ACTIVE' ORDER BY ii.createdAt DESC LIMIT :limit")
    List<InventoryItem> findRecentInventoryItems(@Param("limit") int limit);

    // Items by total value
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.status = 'ACTIVE' ORDER BY ii.totalValue DESC LIMIT :limit")
    List<InventoryItem> findHighestValueItems(@Param("limit") int limit);

    @Query("SELECT ii FROM InventoryItem ii WHERE ii.status = 'ACTIVE' ORDER BY ii.totalValue ASC LIMIT :limit")
    List<InventoryItem> findLowestValueItems(@Param("limit") int limit);
} 