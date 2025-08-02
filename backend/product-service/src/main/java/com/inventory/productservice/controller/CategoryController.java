package com.inventory.productservice.controller;

import com.inventory.productservice.entity.Category;
import com.inventory.productservice.service.CategoryService;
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
 * REST Controller for Category management operations.
 * Provides endpoints for category CRUD operations, hierarchy management, and search.
 */
@RestController
@RequestMapping("/api/v1/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // Basic CRUD Operations

    /**
     * Create a new category
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> createCategory(@RequestBody Category category) {
        try {
            Category createdCategory = categoryService.createCategory(category);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Category created successfully");
            response.put("data", createdCategory);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to create category: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get category by ID
     */
    @GetMapping("/{categoryId}")
    public ResponseEntity<Map<String, Object>> getCategoryById(@PathVariable Long categoryId) {
        try {
            Optional<Category> category = categoryService.getCategoryById(categoryId);
            Map<String, Object> response = new HashMap<>();
            if (category.isPresent()) {
                response.put("success", true);
                response.put("data", category.get());
            } else {
                response.put("success", false);
                response.put("message", "Category not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get category: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get category by name
     */
    @GetMapping("/name/{categoryName}")
    public ResponseEntity<Map<String, Object>> getCategoryByName(@PathVariable String categoryName) {
        try {
            Optional<Category> category = categoryService.getCategoryByName(categoryName);
            Map<String, Object> response = new HashMap<>();
            if (category.isPresent()) {
                response.put("success", true);
                response.put("data", category.get());
            } else {
                response.put("success", false);
                response.put("message", "Category not found");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get category: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Update category
     */
    @PutMapping("/{categoryId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> updateCategory(@PathVariable Long categoryId, @RequestBody Category category) {
        try {
            Category updatedCategory = categoryService.updateCategory(categoryId, category);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Category updated successfully");
            response.put("data", updatedCategory);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update category: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Delete category
     */
    @DeleteMapping("/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteCategory(@PathVariable Long categoryId) {
        try {
            categoryService.deleteCategory(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Category deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete category: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get all categories with pagination
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Category> categories = categoryService.getAllCategories(pageable);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories.getContent());
            response.put("pagination", Map.of(
                "currentPage", categories.getNumber(),
                "totalPages", categories.getTotalPages(),
                "totalElements", categories.getTotalElements(),
                "size", categories.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get categories: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Hierarchy Operations

    /**
     * Get root categories
     */
    @GetMapping("/root")
    public ResponseEntity<Map<String, Object>> getRootCategories() {
        try {
            List<Category> categories = categoryService.getRootCategories();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get root categories: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get subcategories
     */
    @GetMapping("/{categoryId}/subcategories")
    public ResponseEntity<Map<String, Object>> getSubcategories(@PathVariable Long categoryId) {
        try {
            List<Category> categories = categoryService.getSubcategories(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get subcategories: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get category path
     */
    @GetMapping("/{categoryId}/path")
    public ResponseEntity<Map<String, Object>> getCategoryPath(@PathVariable Long categoryId) {
        try {
            List<Category> categories = categoryService.getCategoryPath(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get category path: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get category tree
     */
    @GetMapping("/tree")
    public ResponseEntity<Map<String, Object>> getCategoryTree() {
        try {
            List<Category> categories = categoryService.getCategoryTree();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get category tree: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get category ancestors
     */
    @GetMapping("/{categoryId}/ancestors")
    public ResponseEntity<Map<String, Object>> getCategoryAncestors(@PathVariable Long categoryId) {
        try {
            List<Category> categories = categoryService.getCategoryAncestors(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get category ancestors: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get category descendants
     */
    @GetMapping("/{categoryId}/descendants")
    public ResponseEntity<Map<String, Object>> getCategoryDescendants(@PathVariable Long categoryId) {
        try {
            List<Category> categories = categoryService.getCategoryDescendants(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get category descendants: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Move category
     */
    @PutMapping("/{categoryId}/move")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> moveCategory(
            @PathVariable Long categoryId, 
            @RequestBody Map<String, Long> moveRequest) {
        try {
            Long newParentCategoryId = moveRequest.get("parentCategoryId");
            categoryService.moveCategory(categoryId, newParentCategoryId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Category moved successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to move category: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Set category as root
     */
    @PutMapping("/{categoryId}/set-root")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> setCategoryAsRoot(@PathVariable Long categoryId) {
        try {
            categoryService.setCategoryAsRoot(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Category set as root successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to set category as root: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Search and Filter Operations

    /**
     * Search categories
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchCategories(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Category> categories = categoryService.searchCategories(searchTerm, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories.getContent());
            response.put("pagination", Map.of(
                "currentPage", categories.getNumber(),
                "totalPages", categories.getTotalPages(),
                "totalElements", categories.getTotalElements(),
                "size", categories.getSize()
            ));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to search categories: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get categories by level
     */
    @GetMapping("/level/{level}")
    public ResponseEntity<Map<String, Object>> getCategoriesByLevel(@PathVariable int level) {
        try {
            List<Category> categories = categoryService.getCategoriesByLevel(level);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get categories by level: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get active categories
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, Object>> getActiveCategories() {
        try {
            List<Category> categories = categoryService.getActiveCategories();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get active categories: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get inactive categories
     */
    @GetMapping("/inactive")
    public ResponseEntity<Map<String, Object>> getInactiveCategories() {
        try {
            List<Category> categories = categoryService.getInactiveCategories();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get inactive categories: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Product-related Operations

    /**
     * Get product count by category
     */
    @GetMapping("/{categoryId}/product-count")
    public ResponseEntity<Map<String, Object>> getProductCountByCategory(@PathVariable Long categoryId) {
        try {
            long count = categoryService.getProductCountByCategory(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Map.of("categoryId", categoryId, "productCount", count));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get product count: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get categories with products
     */
    @GetMapping("/with-products")
    public ResponseEntity<Map<String, Object>> getCategoriesWithProducts() {
        try {
            List<Category> categories = categoryService.getCategoriesWithProducts();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get categories with products: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get empty categories
     */
    @GetMapping("/empty")
    public ResponseEntity<Map<String, Object>> getEmptyCategories() {
        try {
            List<Category> categories = categoryService.getEmptyCategories();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", categories);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get empty categories: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Statistics Operations

    /**
     * Get category statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<Map<String, Object>> getCategoryStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalCategories", categoryService.getTotalCategoryCount());
            statistics.put("activeCategories", categoryService.getActiveCategoryCount());
            statistics.put("inactiveCategories", categoryService.getInactiveCategoryCount());
            statistics.put("rootCategories", categoryService.getRootCategoryCount());
            statistics.put("leafCategories", categoryService.getLeafCategoryCount());
            statistics.put("maxDepth", categoryService.getMaxCategoryDepth());
            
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

    // Hierarchy Validation Operations

    /**
     * Check if category is root
     */
    @GetMapping("/{categoryId}/is-root")
    public ResponseEntity<Map<String, Object>> isCategoryRoot(@PathVariable Long categoryId) {
        try {
            boolean isRoot = categoryService.isCategoryRoot(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("isRoot", isRoot);
            response.put("message", isRoot ? "Category is root" : "Category is not root");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to check if category is root: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Check if category is leaf
     */
    @GetMapping("/{categoryId}/is-leaf")
    public ResponseEntity<Map<String, Object>> isCategoryLeaf(@PathVariable Long categoryId) {
        try {
            boolean isLeaf = categoryService.isCategoryLeaf(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("isLeaf", isLeaf);
            response.put("message", isLeaf ? "Category is leaf" : "Category is not leaf");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to check if category is leaf: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get category depth
     */
    @GetMapping("/{categoryId}/depth")
    public ResponseEntity<Map<String, Object>> getCategoryDepth(@PathVariable Long categoryId) {
        try {
            int depth = categoryService.getCategoryDepth(categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Map.of("categoryId", categoryId, "depth", depth));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get category depth: " + e.getMessage());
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
            health.put("status", categoryService.isServiceHealthy() ? "HEALTHY" : "UNHEALTHY");
            health.put("serviceStatus", categoryService.getServiceStatus());
            health.put("hierarchyConsistent", categoryService.isHierarchyConsistent());
            health.put("hierarchyIssues", categoryService.getHierarchyIssues());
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