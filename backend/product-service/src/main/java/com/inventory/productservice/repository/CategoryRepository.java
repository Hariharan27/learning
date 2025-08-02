package com.inventory.productservice.repository;

import com.inventory.productservice.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Basic CRUD operations
    Optional<Category> findByName(String name);
    Optional<Category> findByNameAndIsActiveTrue(String name);

    // Search operations
    @Query("SELECT c FROM Category c WHERE " +
           "(:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:isActive IS NULL OR c.isActive = :isActive)")
    Page<Category> findCategoriesByCriteria(
            @Param("name") String name,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );

    // Hierarchy queries
    List<Category> findByParentCategoryIdIsNull();
    List<Category> findByParentCategoryIdIsNullAndIsActiveTrue();
    List<Category> findByParentCategoryId(Long parentCategoryId);
    List<Category> findByParentCategoryIdAndIsActiveTrue(Long parentCategoryId);

    // Active categories
    List<Category> findByIsActiveTrue();
    List<Category> findByIsActiveTrueOrderBySortOrderAsc();
    long countByIsActiveTrue();
    long countByIsActiveFalse();

    // Sort order queries
    List<Category> findAllByOrderBySortOrderAsc();
    List<Category> findByIsActiveTrueOrderBySortOrderAsc();

    // Full-text search (PostgreSQL specific)
    @Query(value = "SELECT * FROM categories WHERE " +
           "to_tsvector('english', name || ' ' || COALESCE(description, '')) @@ plainto_tsquery('english', :searchTerm) " +
           "AND is_active = true", nativeQuery = true)
    List<Category> searchCategoriesByFullText(@Param("searchTerm") String searchTerm);

    // Statistics queries
    @Query("SELECT COUNT(c) FROM Category c WHERE c.createdAt >= :startDate AND c.createdAt < :endDate")
    long countCategoriesCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT c.isActive, COUNT(c) FROM Category c GROUP BY c.isActive")
    List<Object[]> countCategoriesByStatus();

    @Query("SELECT c.parentCategory.id, COUNT(c) FROM Category c WHERE c.parentCategory IS NOT NULL GROUP BY c.parentCategory.id")
    List<Object[]> countSubCategoriesByParent();

    // Performance queries
    @Query("SELECT c FROM Category c WHERE c.createdAt >= :since ORDER BY c.createdAt DESC")
    List<Category> findCategoriesCreatedSince(@Param("since") LocalDateTime since);

    @Query("SELECT c FROM Category c WHERE c.updatedAt >= :since ORDER BY c.updatedAt DESC")
    List<Category> findCategoriesUpdatedSince(@Param("since") LocalDateTime since);

    // Bulk operations
    @Query("UPDATE Category c SET c.isActive = :isActive WHERE c.id IN :categoryIds")
    void updateActiveStatusByIds(@Param("categoryIds") List<Long> categoryIds, @Param("isActive") Boolean isActive);

    @Query("UPDATE Category c SET c.sortOrder = :sortOrder WHERE c.id = :categoryId")
    void updateSortOrder(@Param("categoryId") Long categoryId, @Param("sortOrder") Integer sortOrder);

    // Existence checks
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);

    // Category tree queries
    @Query("SELECT c FROM Category c WHERE c.parentCategory IS NULL ORDER BY c.sortOrder ASC")
    List<Category> findRootCategories();

    @Query("SELECT c FROM Category c WHERE c.parentCategory IS NULL AND c.isActive = true ORDER BY c.sortOrder ASC")
    List<Category> findActiveRootCategories();

    // Subcategory queries
    @Query("SELECT c FROM Category c WHERE c.parentCategory.id = :parentId ORDER BY c.sortOrder ASC")
    List<Category> findSubCategoriesByParentId(@Param("parentId") Long parentId);

    @Query("SELECT c FROM Category c WHERE c.parentCategory.id = :parentId AND c.isActive = true ORDER BY c.sortOrder ASC")
    List<Category> findActiveSubCategoriesByParentId(@Param("parentId") Long parentId);

    // Category with product count
    @Query("SELECT c, COUNT(p) FROM Category c LEFT JOIN c.products p WHERE c.isActive = true GROUP BY c ORDER BY c.sortOrder ASC")
    List<Object[]> findCategoriesWithProductCount();

    @Query("SELECT c, COUNT(p) FROM Category c LEFT JOIN c.products p WHERE c.parentCategory.id = :parentId AND c.isActive = true GROUP BY c ORDER BY c.sortOrder ASC")
    List<Object[]> findSubCategoriesWithProductCount(@Param("parentId") Long parentId);

    // Category depth queries
    @Query("SELECT c FROM Category c WHERE c.parentCategory IS NULL")
    List<Category> findLevel1Categories();

    @Query("SELECT c FROM Category c WHERE c.parentCategory IS NOT NULL AND c.parentCategory.parentCategory IS NULL")
    List<Category> findLevel2Categories();

    @Query("SELECT c FROM Category c WHERE c.parentCategory IS NOT NULL AND c.parentCategory.parentCategory IS NOT NULL")
    List<Category> findLevel3Categories();

    // Category path queries
    @Query("SELECT c FROM Category c WHERE c.id = :categoryId")
    Category findCategoryWithPath(@Param("categoryId") Long categoryId);

    // Recent categories
    @Query("SELECT c FROM Category c WHERE c.isActive = true ORDER BY c.createdAt DESC LIMIT :limit")
    List<Category> findRecentCategories(@Param("limit") int limit);

    // Categories by product count
    @Query("SELECT c FROM Category c LEFT JOIN c.products p WHERE c.isActive = true GROUP BY c ORDER BY COUNT(p) DESC LIMIT :limit")
    List<Category> findTopCategoriesByProductCount(@Param("limit") int limit);
} 