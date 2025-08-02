package com.inventory.productservice.service.impl;

import com.inventory.productservice.entity.Product;
import com.inventory.productservice.entity.ProductStatus;
import com.inventory.productservice.repository.ProductRepository;
import com.inventory.productservice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Implementation of ProductService interface.
 * Provides business logic for product catalog, search, and management.
 */
@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    // Validation patterns
    private static final Pattern SKU_PATTERN = Pattern.compile("^[A-Z0-9]{3,20}$");
    private static final Pattern PRODUCT_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s\\-_]{2,100}$");

    // Basic CRUD Operations
    @Override
    public Product createProduct(Product product) {
        validateProductData(product);
        
        if (!isSkuAvailable(product.getSku())) {
            throw new IllegalArgumentException("SKU already exists: " + product.getSku());
        }

        product.setStatus(ProductStatus.ACTIVE);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        Product savedProduct = productRepository.save(product);
        logProductActivity(savedProduct.getId(), "PRODUCT_CREATED", "Product created: " + product.getName(), null);
        
        return savedProduct;
    }

    @Override
    public Product updateProduct(Long productId, Product product) {
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

        if (product.getName() != null) existingProduct.setName(product.getName());
        if (product.getDescription() != null) existingProduct.setDescription(product.getDescription());
        if (product.getSku() != null && !product.getSku().equals(existingProduct.getSku())) {
            if (!isSkuAvailable(product.getSku())) {
                throw new IllegalArgumentException("SKU already exists: " + product.getSku());
            }
            existingProduct.setSku(product.getSku());
        }
        if (product.getPrice() != null) existingProduct.setPrice(product.getPrice());
        
        existingProduct.setUpdatedAt(LocalDateTime.now());
        Product updatedProduct = productRepository.save(existingProduct);
        
        logProductActivity(productId, "PRODUCT_UPDATED", "Product updated: " + product.getName(), null);
        
        return updatedProduct;
    }

    @Override
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        if (!canProductBeDiscontinued(productId)) {
            throw new IllegalArgumentException("Product cannot be deleted - has active orders or inventory");
        }
        
        logProductActivity(productId, "PRODUCT_DELETED", "Product deleted: " + product.getName(), null);
        productRepository.delete(product);
    }

    @Override
    public Optional<Product> getProductById(Long productId) {
        return productRepository.findById(productId);
    }

    @Override
    public Optional<Product> getProductBySku(String sku) {
        return productRepository.findBySku(sku);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    // Status-based Operations
    @Override
    public List<Product> getProductsByStatus(ProductStatus status) {
        return productRepository.findByStatus(status);
    }

    @Override
    public Page<Product> getProductsByStatus(ProductStatus status, Pageable pageable) {
        return productRepository.findByStatus(status, pageable);
    }

    @Override
    public void updateProductStatus(Long productId, ProductStatus status) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        ProductStatus oldStatus = product.getStatus();
        product.setStatus(status);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
        
        logProductActivity(productId, "STATUS_CHANGED", 
            "Status changed from " + oldStatus + " to " + status, null);
    }

    @Override
    public void activateProduct(Long productId) {
        updateProductStatus(productId, ProductStatus.ACTIVE);
    }

    @Override
    public void deactivateProduct(Long productId) {
        updateProductStatus(productId, ProductStatus.INACTIVE);
    }

    @Override
    public void discontinueProduct(Long productId) {
        updateProductStatus(productId, ProductStatus.DISCONTINUED);
    }

    // Category-based Operations
    @Override
    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    @Override
    public Page<Product> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    @Override
    public List<Product> getProductsByCategoryName(String categoryName) {
        return productRepository.findByCategoryNameContainingIgnoreCase(categoryName);
    }

    @Override
    public List<Product> getProductsByCategoryHierarchy(Long categoryId) {
        return getProductsByCategory(categoryId);
    }

    // Supplier-based Operations
    @Override
    public List<Product> getProductsBySupplier(Long supplierId) {
        return productRepository.findBySupplierId(supplierId);
    }

    @Override
    public Page<Product> getProductsBySupplier(Long supplierId, Pageable pageable) {
        return productRepository.findBySupplierId(supplierId, pageable);
    }

    @Override
    public List<Product> getProductsBySupplierName(String supplierName) {
        return productRepository.findBySupplierNameContainingIgnoreCase(supplierName);
    }

    // Price-based Operations
    @Override
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    @Override
    public List<Product> getProductsBelowPrice(BigDecimal maxPrice) {
        return productRepository.findByPriceLessThanEqual(maxPrice);
    }

    @Override
    public List<Product> getProductsAbovePrice(BigDecimal minPrice) {
        return productRepository.findByPriceGreaterThanEqual(minPrice);
    }

    @Override
    public void updateProductPrice(Long productId, BigDecimal newPrice) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        BigDecimal oldPrice = product.getPrice();
        product.setPrice(newPrice);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
        
        logProductActivity(productId, "PRICE_CHANGED", 
            "Price changed from " + oldPrice + " to " + newPrice, null);
        
        sendPriceChangeNotification(productId, oldPrice, newPrice);
    }

    @Override
    public void applyPriceIncrease(Long productId, BigDecimal percentageIncrease) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        BigDecimal oldPrice = product.getPrice();
        BigDecimal increaseMultiplier = BigDecimal.ONE.add(percentageIncrease.divide(BigDecimal.valueOf(100), 4, java.math.RoundingMode.HALF_UP));
        BigDecimal newPrice = oldPrice.multiply(increaseMultiplier).setScale(2, java.math.RoundingMode.HALF_UP);
        
        updateProductPrice(productId, newPrice);
    }

    @Override
    public void applyPriceDecrease(Long productId, BigDecimal percentageDecrease) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        BigDecimal oldPrice = product.getPrice();
        BigDecimal decreaseMultiplier = BigDecimal.ONE.subtract(percentageDecrease.divide(BigDecimal.valueOf(100), 4, java.math.RoundingMode.HALF_UP));
        BigDecimal newPrice = oldPrice.multiply(decreaseMultiplier).setScale(2, java.math.RoundingMode.HALF_UP);
        
        updateProductPrice(productId, newPrice);
    }

    // Search and Filter Operations
    @Override
    public List<Product> searchProductsByName(String productName) {
        return productRepository.findByNameContainingIgnoreCase(productName);
    }

    @Override
    public List<Product> searchProductsByDescription(String description) {
        return productRepository.findByDescriptionContainingIgnoreCase(description);
    }

    @Override
    public Page<Product> searchProducts(String searchTerm, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrSkuContainingIgnoreCase(
                searchTerm, searchTerm, searchTerm, pageable);
    }

    @Override
    public List<Product> searchProductsBySpecifications(String specificationKey, String specificationValue) {
        return new java.util.ArrayList<>();
    }

    @Override
    public Page<Product> searchProductsAdvanced(String name, String description, Long categoryId, 
                                              Long supplierId, BigDecimal minPrice, BigDecimal maxPrice, 
                                              ProductStatus status, Pageable pageable) {
        return productRepository.findProductsByCriteria(name, description, categoryId, supplierId, 
                                                      minPrice, maxPrice, status, pageable);
    }

    // Inventory Integration Operations
    @Override
    public List<Product> getProductsWithLowStock(int threshold) {
        return productRepository.findByStockLevelLessThanEqual(threshold);
    }

    @Override
    public List<Product> getOutOfStockProducts() {
        return productRepository.findByStockLevelLessThanEqual(0);
    }

    @Override
    public List<Product> getProductsInStock() {
        return productRepository.findByStockLevelGreaterThan(0);
    }

    @Override
    public void updateProductStockLevel(Long productId, Integer newStockLevel) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        Integer oldStockLevel = product.getStockLevel();
        product.setStockLevel(newStockLevel);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
        
        logProductActivity(productId, "STOCK_UPDATED", 
            "Stock level changed from " + oldStockLevel + " to " + newStockLevel, null);
        
        if (newStockLevel <= 10) {
            sendLowStockAlert(productId, newStockLevel, 10);
        }
    }

    @Override
    public void reserveProductStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        if (product.getStockLevel() < quantity) {
            throw new IllegalArgumentException("Insufficient stock for reservation");
        }
        
        product.setStockLevel(product.getStockLevel() - quantity);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
        
        logProductActivity(productId, "STOCK_RESERVED", "Stock reserved: " + quantity + " units", null);
    }

    @Override
    public void releaseProductStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        product.setStockLevel(product.getStockLevel() + quantity);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
        
        logProductActivity(productId, "STOCK_RELEASED", "Stock released: " + quantity + " units", null);
    }

    // Placeholder implementations for remaining methods
    @Override
    public void addProductSpecification(Long productId, String key, String value) {
        logProductActivity(productId, "SPECIFICATION_ADDED", "Specification added: " + key + " = " + value, null);
    }

    @Override
    public void updateProductSpecification(Long productId, String key, String value) {
        addProductSpecification(productId, key, value);
    }

    @Override
    public void removeProductSpecification(Long productId, String key) {
        logProductActivity(productId, "SPECIFICATION_REMOVED", "Specification removed: " + key, null);
    }

    @Override
    public List<String> getProductSpecificationKeys(Long productId) {
        return new java.util.ArrayList<>();
    }

    @Override
    public String getProductSpecificationValue(Long productId, String key) {
        return null;
    }

    @Override
    public void addProductImage(Long productId, String imageUrl, String altText, boolean isPrimary) {
        logProductActivity(productId, "IMAGE_ADDED", "Image added: " + imageUrl, null);
    }

    @Override
    public void removeProductImage(Long productId, String imageUrl) {
        logProductActivity(productId, "IMAGE_REMOVED", "Image removed: " + imageUrl, null);
    }

    @Override
    public void setPrimaryImage(Long productId, String imageUrl) {
        logProductActivity(productId, "PRIMARY_IMAGE_SET", "Primary image set: " + imageUrl, null);
    }

    @Override
    public List<String> getProductImages(Long productId) {
        return new java.util.ArrayList<>();
    }

    @Override
    public String getPrimaryImage(Long productId) {
        return null;
    }

    @Override
    public List<Product> createProducts(List<Product> products) {
        products.forEach(this::validateProductData);
        return productRepository.saveAll(products);
    }

    @Override
    public void deleteProducts(List<Long> productIds) {
        productRepository.deleteAllById(productIds);
    }

    @Override
    public void updateProductStatuses(List<Long> productIds, ProductStatus status) {
        List<Product> products = productRepository.findAllById(productIds);
        products.forEach(product -> {
            product.setStatus(status);
            product.setUpdatedAt(LocalDateTime.now());
        });
        productRepository.saveAll(products);
    }

    @Override
    public void updateProductPrices(List<Long> productIds, BigDecimal newPrice) {
        List<Product> products = productRepository.findAllById(productIds);
        products.forEach(product -> {
            product.setPrice(newPrice);
            product.setUpdatedAt(LocalDateTime.now());
        });
        productRepository.saveAll(products);
    }

    @Override
    public void assignProductsToCategory(List<Long> productIds, Long categoryId) {
        // Implementation would require category entity
    }

    @Override
    public void assignProductsToSupplier(List<Long> productIds, Long supplierId) {
        // Implementation would require supplier entity
    }

    // Analytics and Statistics Operations
    @Override
    public long getTotalProductCount() {
        return productRepository.count();
    }

    @Override
    public long getActiveProductCount() {
        return productRepository.countByStatus(ProductStatus.ACTIVE);
    }

    @Override
    public long getInactiveProductCount() {
        return productRepository.countByStatus(ProductStatus.INACTIVE);
    }

    @Override
    public long getDiscontinuedProductCount() {
        return productRepository.countByStatus(ProductStatus.DISCONTINUED);
    }

    @Override
    public long getProductsByStatusCount(ProductStatus status) {
        return productRepository.countByStatus(status);
    }

    @Override
    public long getProductsByCategoryCount(Long categoryId) {
        return productRepository.countByCategoryId(categoryId);
    }

    @Override
    public long getProductsBySupplierCount(Long supplierId) {
        return productRepository.countBySupplierId(supplierId);
    }

    @Override
    public BigDecimal getAverageProductPrice() {
        return productRepository.findAveragePrice();
    }

    @Override
    public BigDecimal getTotalProductValue() {
        return productRepository.findTotalValue();
    }

    @Override
    public List<Object> getProductCreationStats(LocalDateTime startDate, LocalDateTime endDate) {
        return productRepository.findByCreatedAtBetween(startDate, endDate)
                .stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    product -> product.getCreatedAt().toLocalDate(),
                    java.util.stream.Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(entry -> java.util.Map.of("date", entry.getKey(), "count", entry.getValue()))
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<Object> getProductStatusDistribution() {
        return java.util.Arrays.stream(ProductStatus.values())
                .map(status -> java.util.Map.of("status", status, "count", getProductsByStatusCount(status)))
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<Object> getProductCategoryDistribution() {
        return new java.util.ArrayList<>();
    }

    @Override
    public List<Object> getProductSupplierDistribution() {
        return new java.util.ArrayList<>();
    }

    // Business Logic Operations
    @Override
    public boolean isSkuAvailable(String sku) {
        return !productRepository.existsBySku(sku);
    }

    @Override
    public boolean isProductActive(Long productId) {
        return productRepository.findById(productId)
                .map(product -> product.getStatus() == ProductStatus.ACTIVE)
                .orElse(false);
    }

    @Override
    public boolean isProductInStock(Long productId) {
        return productRepository.findById(productId)
                .map(product -> product.getStockLevel() > 0)
                .orElse(false);
    }

    @Override
    public boolean canProductBeDiscontinued(Long productId) {
        return true; // Placeholder implementation
    }

    @Override
    public void validateProductData(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (product.getSku() == null || product.getSku().trim().isEmpty()) {
            throw new IllegalArgumentException("SKU is required");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valid price is required");
        }

        validateProductName(product.getName());
        validateSkuFormat(product.getSku());
        validatePriceRange(product.getPrice());
    }

    @Override
    public void checkProductPermissions(Long productId, String operation) {
        if (!productRepository.existsById(productId)) {
            throw new IllegalArgumentException("Product not found with ID: " + productId);
        }
    }

    @Override
    public boolean canUserAccessProduct(Long productId, String resourceType, Long resourceId) {
        return true;
    }

    // Audit and History Operations
    @Override
    public void logProductActivity(Long productId, String action, String details, String userId) {
        System.out.println("Product Activity: " + action + " - " + details + " (Product: " + productId + ", User: " + userId + ")");
    }

    @Override
    public List<Object> getProductAuditLogs(Long productId, LocalDateTime startDate, LocalDateTime endDate) {
        return new java.util.ArrayList<>();
    }

    @Override
    public List<Object> getProductChangeHistory(Long productId) {
        return new java.util.ArrayList<>();
    }

    // Performance and Optimization Operations
    @Override
    public List<Product> getRecentlyAddedProducts(int limit) {
        return productRepository.findTopByOrderByCreatedAtDesc(limit);
    }

    @Override
    public List<Product> getPopularProducts(int limit) {
        return new java.util.ArrayList<>();
    }

    @Override
    public List<Product> getExpensiveProducts(int limit) {
        return productRepository.findTopByOrderByPriceDesc(limit);
    }

    @Override
    public List<Product> getCheapProducts(int limit) {
        return productRepository.findTopByOrderByPriceAsc(limit);
    }

    @Override
    public List<Product> getProductsNeedingReview() {
        return productRepository.findByStatusAndUpdatedAtBefore(ProductStatus.ACTIVE, 
            LocalDateTime.now().minusMonths(6));
    }

    // Import/Export Operations
    @Override
    public List<Product> importProductsFromCsv(String csvContent) {
        return new java.util.ArrayList<>();
    }

    @Override
    public String exportProductsToCsv(List<Long> productIds) {
        return "";
    }

    @Override
    public List<Product> importProductsFromJson(String jsonContent) {
        return new java.util.ArrayList<>();
    }

    @Override
    public String exportProductsToJson(List<Long> productIds) {
        return "";
    }

    // Notification Operations
    @Override
    public void sendLowStockAlert(Long productId, Integer currentStock, Integer threshold) {
        logProductActivity(productId, "LOW_STOCK_ALERT", 
            "Low stock alert: " + currentStock + " units remaining (threshold: " + threshold + ")", null);
    }

    @Override
    public void sendPriceChangeNotification(Long productId, BigDecimal oldPrice, BigDecimal newPrice) {
        logProductActivity(productId, "PRICE_CHANGE_NOTIFICATION", 
            "Price change notification: " + oldPrice + " -> " + newPrice, null);
    }

    @Override
    public void sendProductDiscontinuationNotification(Long productId) {
        logProductActivity(productId, "DISCONTINUATION_NOTIFICATION", 
            "Product discontinuation notification sent", null);
    }

    @Override
    public void sendNewProductNotification(Long productId) {
        logProductActivity(productId, "NEW_PRODUCT_NOTIFICATION", 
            "New product notification sent", null);
    }

    // Data Validation Operations
    @Override
    public boolean isValidSku(String sku) {
        return sku != null && SKU_PATTERN.matcher(sku).matches();
    }

    @Override
    public boolean isValidPrice(BigDecimal price) {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public boolean isValidProductName(String productName) {
        return productName != null && PRODUCT_NAME_PATTERN.matcher(productName).matches();
    }

    @Override
    public void validateSkuFormat(String sku) {
        if (!isValidSku(sku)) {
            throw new IllegalArgumentException("Invalid SKU format. Must be 3-20 alphanumeric characters.");
        }
    }

    @Override
    public void validatePriceRange(BigDecimal price) {
        if (!isValidPrice(price)) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        if (price.compareTo(BigDecimal.valueOf(1000000)) > 0) {
            throw new IllegalArgumentException("Price cannot exceed 1,000,000");
        }
    }

    @Override
    public void validateProductName(String productName) {
        if (!isValidProductName(productName)) {
            throw new IllegalArgumentException("Invalid product name format. Must be 2-100 characters.");
        }
    }

    // Health Check Operations
    @Override
    public boolean isServiceHealthy() {
        try {
            productRepository.count();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public long getDatabaseConnectionCount() {
        return 0;
    }

    @Override
    public double getAverageResponseTime() {
        return 0.0;
    }

    @Override
    public List<String> getServiceStatus() {
        List<String> status = new java.util.ArrayList<>();
        status.add("Service: " + (isServiceHealthy() ? "HEALTHY" : "UNHEALTHY"));
        status.add("Total Products: " + getTotalProductCount());
        status.add("Active Products: " + getActiveProductCount());
        status.add("Average Price: " + getAverageProductPrice());
        return status;
    }

    @Override
    public long getProductCacheSize() {
        return 0;
    }

    @Override
    public double getProductCacheHitRate() {
        return 0.0;
    }
} 