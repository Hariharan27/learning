package com.inventory.productservice.service;

import com.inventory.productservice.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Category management operations.
 * Provides business logic for product category hierarchy and management.
 */
public interface CategoryService {

    // Basic CRUD Operations
    Category createCategory(Category category);
    Category updateCategory(Long categoryId, Category category);
    void deleteCategory(Long categoryId);
    Optional<Category> getCategoryById(Long categoryId);
    Optional<Category> getCategoryByName(String categoryName);
    List<Category> getAllCategories();
    Page<Category> getAllCategories(Pageable pageable);

    // Hierarchy Operations
    List<Category> getRootCategories();
    List<Category> getSubcategories(Long parentCategoryId);
    List<Category> getCategoryPath(Long categoryId);
    List<Category> getCategoryTree();
    List<Category> getCategoryAncestors(Long categoryId);
    List<Category> getCategoryDescendants(Long categoryId);
    void moveCategory(Long categoryId, Long newParentCategoryId);
    void setCategoryAsRoot(Long categoryId);

    // Search and Filter Operations
    List<Category> searchCategoriesByName(String categoryName);
    List<Category> searchCategoriesByDescription(String description);
    Page<Category> searchCategories(String searchTerm, Pageable pageable);
    List<Category> getCategoriesByLevel(int level);
    List<Category> getActiveCategories();
    List<Category> getInactiveCategories();

    // Product-related Operations
    long getProductCountByCategory(Long categoryId);
    long getProductCountByCategoryAndStatus(Long categoryId, String status);
    List<Object> getCategoryProductStatistics(Long categoryId);
    List<Category> getCategoriesWithProducts();
    List<Category> getEmptyCategories();
    List<Category> getCategoriesWithLowStockProducts(int threshold);

    // Bulk Operations
    List<Category> createCategories(List<Category> categories);
    void deleteCategories(List<Long> categoryIds);
    void activateCategories(List<Long> categoryIds);
    void deactivateCategories(List<Long> categoryIds);
    void moveCategoriesToParent(List<Long> categoryIds, Long parentCategoryId);

    // Analytics and Statistics Operations
    long getTotalCategoryCount();
    long getActiveCategoryCount();
    long getInactiveCategoryCount();
    long getRootCategoryCount();
    long getLeafCategoryCount();
    int getMaxCategoryDepth();
    List<Object> getCategoryLevelDistribution();
    List<Object> getCategoryProductDistribution();
    List<Object> getCategoryCreationStats(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getCategoryActivityStats(LocalDateTime startDate, LocalDateTime endDate);

    // Business Logic Operations
    boolean isCategoryActive(Long categoryId);
    boolean isCategoryRoot(Long categoryId);
    boolean isCategoryLeaf(Long categoryId);
    boolean canCategoryBeDeleted(Long categoryId);
    boolean canCategoryBeMoved(Long categoryId, Long newParentCategoryId);
    void validateCategoryData(Category category);
    void checkCategoryPermissions(Long categoryId, String operation);
    boolean canUserAccessCategory(Long categoryId, String resourceType, Long resourceId);

    // Hierarchy Validation Operations
    boolean isValidHierarchy(Category category);
    boolean hasCircularReference(Long categoryId, Long parentCategoryId);
    boolean isDescendantOf(Long categoryId, Long ancestorCategoryId);
    boolean isAncestorOf(Long categoryId, Long descendantCategoryId);
    int getCategoryDepth(Long categoryId);
    int getCategoryLevel(Long categoryId);

    // Audit and History Operations
    void logCategoryActivity(Long categoryId, String action, String details, String userId);
    List<Object> getCategoryAuditLogs(Long categoryId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getCategoryChangeHistory(Long categoryId);

    // Performance and Optimization Operations
    List<Category> getRecentlyAddedCategories(int limit);
    List<Category> getMostUsedCategories(int limit);
    List<Category> getCategoriesNeedingReview();
    List<Category> getOrphanedCategories();
    void optimizeCategoryHierarchy();

    // Import/Export Operations
    List<Category> importCategoriesFromCsv(String csvContent);
    String exportCategoriesToCsv(List<Long> categoryIds);
    List<Category> importCategoriesFromJson(String jsonContent);
    String exportCategoriesToJson(List<Long> categoryIds);
    String exportCategoryTree();

    // Notification Operations
    void sendCategoryCreationNotification(Long categoryId);
    void sendCategoryUpdateNotification(Long categoryId);
    void sendCategoryDeletionNotification(Long categoryId);
    void sendCategoryMoveNotification(Long categoryId, Long oldParentId, Long newParentId);

    // Data Validation Operations
    boolean isValidCategoryName(String categoryName);
    boolean isValidCategoryDescription(String description);
    boolean isValidCategorySlug(String slug);
    void validateCategoryName(String categoryName);
    void validateCategoryDescription(String description);
    void validateCategorySlug(String slug);
    void validateCategoryHierarchy(Category category);

    // Health Check Operations
    boolean isServiceHealthy();
    long getDatabaseConnectionCount();
    double getAverageResponseTime();
    List<String> getServiceStatus();
    long getCategoryCacheSize();
    double getCategoryCacheHitRate();
    boolean isHierarchyConsistent();
    List<String> getHierarchyIssues();
} 