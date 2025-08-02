package com.inventory.productservice.service;

import com.inventory.productservice.entity.Product;
import com.inventory.productservice.entity.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Product management operations.
 * Provides business logic for product catalog, search, and management.
 */
public interface ProductService {

    // Basic CRUD Operations
    Product createProduct(Product product);
    Product updateProduct(Long productId, Product product);
    void deleteProduct(Long productId);
    Optional<Product> getProductById(Long productId);
    Optional<Product> getProductBySku(String sku);
    List<Product> getAllProducts();
    Page<Product> getAllProducts(Pageable pageable);

    // Status-based Operations
    List<Product> getProductsByStatus(ProductStatus status);
    Page<Product> getProductsByStatus(ProductStatus status, Pageable pageable);
    void updateProductStatus(Long productId, ProductStatus status);
    void activateProduct(Long productId);
    void deactivateProduct(Long productId);
    void discontinueProduct(Long productId);

    // Category-based Operations
    List<Product> getProductsByCategory(Long categoryId);
    Page<Product> getProductsByCategory(Long categoryId, Pageable pageable);
    List<Product> getProductsByCategoryName(String categoryName);
    List<Product> getProductsByCategoryHierarchy(Long categoryId);

    // Supplier-based Operations
    List<Product> getProductsBySupplier(Long supplierId);
    Page<Product> getProductsBySupplier(Long supplierId, Pageable pageable);
    List<Product> getProductsBySupplierName(String supplierName);

    // Price-based Operations
    List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);
    List<Product> getProductsBelowPrice(BigDecimal maxPrice);
    List<Product> getProductsAbovePrice(BigDecimal minPrice);
    void updateProductPrice(Long productId, BigDecimal newPrice);
    void applyPriceIncrease(Long productId, BigDecimal percentageIncrease);
    void applyPriceDecrease(Long productId, BigDecimal percentageDecrease);

    // Search and Filter Operations
    List<Product> searchProductsByName(String productName);
    List<Product> searchProductsByDescription(String description);
    Page<Product> searchProducts(String searchTerm, Pageable pageable);
    List<Product> searchProductsBySpecifications(String specificationKey, String specificationValue);
    Page<Product> searchProductsAdvanced(String name, String description, Long categoryId, 
                                       Long supplierId, BigDecimal minPrice, BigDecimal maxPrice, 
                                       ProductStatus status, Pageable pageable);

    // Inventory Integration Operations
    List<Product> getProductsWithLowStock(int threshold);
    List<Product> getOutOfStockProducts();
    List<Product> getProductsInStock();
    void updateProductStockLevel(Long productId, Integer newStockLevel);
    void reserveProductStock(Long productId, Integer quantity);
    void releaseProductStock(Long productId, Integer quantity);

    // Specification Operations
    void addProductSpecification(Long productId, String key, String value);
    void updateProductSpecification(Long productId, String key, String value);
    void removeProductSpecification(Long productId, String key);
    List<String> getProductSpecificationKeys(Long productId);
    String getProductSpecificationValue(Long productId, String key);

    // Image Operations
    void addProductImage(Long productId, String imageUrl, String altText, boolean isPrimary);
    void removeProductImage(Long productId, String imageUrl);
    void setPrimaryImage(Long productId, String imageUrl);
    List<String> getProductImages(Long productId);
    String getPrimaryImage(Long productId);

    // Bulk Operations
    List<Product> createProducts(List<Product> products);
    void deleteProducts(List<Long> productIds);
    void updateProductStatuses(List<Long> productIds, ProductStatus status);
    void updateProductPrices(List<Long> productIds, BigDecimal newPrice);
    void assignProductsToCategory(List<Long> productIds, Long categoryId);
    void assignProductsToSupplier(List<Long> productIds, Long supplierId);

    // Analytics and Statistics Operations
    long getTotalProductCount();
    long getActiveProductCount();
    long getInactiveProductCount();
    long getDiscontinuedProductCount();
    long getProductsByStatusCount(ProductStatus status);
    long getProductsByCategoryCount(Long categoryId);
    long getProductsBySupplierCount(Long supplierId);
    BigDecimal getAverageProductPrice();
    BigDecimal getTotalProductValue();
    List<Object> getProductCreationStats(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getProductStatusDistribution();
    List<Object> getProductCategoryDistribution();
    List<Object> getProductSupplierDistribution();

    // Business Logic Operations
    boolean isSkuAvailable(String sku);
    boolean isProductActive(Long productId);
    boolean isProductInStock(Long productId);
    boolean canProductBeDiscontinued(Long productId);
    void validateProductData(Product product);
    void checkProductPermissions(Long productId, String operation);
    boolean canUserAccessProduct(Long productId, String resourceType, Long resourceId);

    // Audit and History Operations
    void logProductActivity(Long productId, String action, String details, String userId);
    List<Object> getProductAuditLogs(Long productId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getProductChangeHistory(Long productId);

    // Performance and Optimization Operations
    List<Product> getRecentlyAddedProducts(int limit);
    List<Product> getPopularProducts(int limit);
    List<Product> getExpensiveProducts(int limit);
    List<Product> getCheapProducts(int limit);
    List<Product> getProductsNeedingReview();

    // Import/Export Operations
    List<Product> importProductsFromCsv(String csvContent);
    String exportProductsToCsv(List<Long> productIds);
    List<Product> importProductsFromJson(String jsonContent);
    String exportProductsToJson(List<Long> productIds);

    // Notification Operations
    void sendLowStockAlert(Long productId, Integer currentStock, Integer threshold);
    void sendPriceChangeNotification(Long productId, BigDecimal oldPrice, BigDecimal newPrice);
    void sendProductDiscontinuationNotification(Long productId);
    void sendNewProductNotification(Long productId);

    // Data Validation Operations
    boolean isValidSku(String sku);
    boolean isValidPrice(BigDecimal price);
    boolean isValidProductName(String productName);
    void validateSkuFormat(String sku);
    void validatePriceRange(BigDecimal price);
    void validateProductName(String productName);

    // Health Check Operations
    boolean isServiceHealthy();
    long getDatabaseConnectionCount();
    double getAverageResponseTime();
    List<String> getServiceStatus();
    long getProductCacheSize();
    double getProductCacheHitRate();
} 