package com.inventory.productservice.repository;

import com.inventory.productservice.entity.Product;
import com.inventory.productservice.entity.ProductStatus;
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
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Basic CRUD operations
    Optional<Product> findBySku(String sku);
    Optional<Product> findByBarcode(String barcode);
    Optional<Product> findBySkuAndStatus(String sku, ProductStatus status);

    // Search operations
    @Query("SELECT p FROM Product p WHERE " +
           "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:supplierId IS NULL OR p.supplier.id = :supplierId) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:isFeatured IS NULL OR p.isFeatured = :isFeatured)")
    Page<Product> findProductsByCriteria(
            @Param("name") String name,
            @Param("categoryId") Long categoryId,
            @Param("supplierId") Long supplierId,
            @Param("status") ProductStatus status,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("isFeatured") Boolean isFeatured,
            Pageable pageable
    );

    // Status-based queries
    List<Product> findByStatus(ProductStatus status);
    List<Product> findByStatusAndIsActiveTrue(ProductStatus status);
    long countByStatus(ProductStatus status);

    // Category-based queries
    List<Product> findByCategoryId(Long categoryId);
    List<Product> findByCategoryIdAndStatus(Long categoryId, ProductStatus status);
    long countByCategoryId(Long categoryId);

    // Supplier-based queries
    List<Product> findBySupplierId(Long supplierId);
    List<Product> findBySupplierIdAndStatus(Long supplierId, ProductStatus status);
    long countBySupplierId(Long supplierId);

    // Featured products
    List<Product> findByIsFeaturedTrue();
    List<Product> findByIsFeaturedTrueAndStatus(ProductStatus status);

    // Price-based queries
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    List<Product> findByPriceGreaterThan(BigDecimal price);
    List<Product> findByPriceLessThan(BigDecimal price);

    // Full-text search (PostgreSQL specific)
    @Query(value = "SELECT * FROM products WHERE " +
           "to_tsvector('english', name || ' ' || COALESCE(description, '') || ' ' || COALESCE(tags, '')) @@ plainto_tsquery('english', :searchTerm) " +
           "AND status = 'ACTIVE'", nativeQuery = true)
    List<Product> searchProductsByFullText(@Param("searchTerm") String searchTerm);

    // Statistics queries
    @Query("SELECT COUNT(p) FROM Product p WHERE p.createdAt >= :startDate AND p.createdAt < :endDate")
    long countProductsCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT p.status, COUNT(p) FROM Product p GROUP BY p.status")
    List<Object[]> countProductsByStatus();

    @Query("SELECT p.category.id, COUNT(p) FROM Product p GROUP BY p.category.id")
    List<Object[]> countProductsByCategory();

    @Query("SELECT p.supplier.id, COUNT(p) FROM Product p GROUP BY p.supplier.id")
    List<Object[]> countProductsBySupplier();

    // Price statistics
    @Query("SELECT AVG(p.price) FROM Product p WHERE p.status = 'ACTIVE'")
    BigDecimal getAveragePrice();

    @Query("SELECT MIN(p.price) FROM Product p WHERE p.status = 'ACTIVE'")
    BigDecimal getMinPrice();

    @Query("SELECT MAX(p.price) FROM Product p WHERE p.status = 'ACTIVE'")
    BigDecimal getMaxPrice();

    // Performance queries
    @Query("SELECT p FROM Product p WHERE p.createdAt >= :since ORDER BY p.createdAt DESC")
    List<Product> findProductsCreatedSince(@Param("since") LocalDateTime since);

    @Query("SELECT p FROM Product p WHERE p.updatedAt >= :since ORDER BY p.updatedAt DESC")
    List<Product> findProductsUpdatedSince(@Param("since") LocalDateTime since);

    // Bulk operations
    @Query("UPDATE Product p SET p.status = :status WHERE p.id IN :productIds")
    void updateStatusByIds(@Param("productIds") List<Long> productIds, @Param("status") ProductStatus status);

    @Query("UPDATE Product p SET p.isFeatured = :isFeatured WHERE p.id IN :productIds")
    void updateFeaturedByIds(@Param("productIds") List<Long> productIds, @Param("isFeatured") Boolean isFeatured);

    // Existence checks
    boolean existsBySku(String sku);
    boolean existsByBarcode(String barcode);
    boolean existsBySkuAndIdNot(String sku, Long id);
    boolean existsByBarcodeAndIdNot(String barcode, Long id);

    // Tag-based queries
    @Query("SELECT p FROM Product p WHERE p.tags LIKE %:tag% AND p.status = 'ACTIVE'")
    List<Product> findByTag(@Param("tag") String tag);

    // Weight-based queries
    List<Product> findByWeightKgBetween(BigDecimal minWeight, BigDecimal maxWeight);
    List<Product> findByWeightKgGreaterThan(BigDecimal weight);

    // Recent products
    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' ORDER BY p.createdAt DESC LIMIT :limit")
    List<Product> findRecentProducts(@Param("limit") int limit);

    // Top products by price
    @Query("SELECT p FROM Product p WHERE p.status = 'ACTIVE' ORDER BY p.price DESC LIMIT :limit")
    List<Product> findTopPricedProducts(@Param("limit") int limit);

    // Products by profit margin
    @Query("SELECT p FROM Product p WHERE p.costPrice IS NOT NULL AND p.price IS NOT NULL " +
           "ORDER BY (p.price - p.costPrice) / p.costPrice DESC LIMIT :limit")
    List<Product> findTopProfitMarginProducts(@Param("limit") int limit);
} 