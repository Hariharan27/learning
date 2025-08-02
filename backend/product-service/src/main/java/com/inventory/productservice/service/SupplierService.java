package com.inventory.productservice.service;

import com.inventory.productservice.entity.Supplier;
import com.inventory.productservice.entity.SupplierStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Supplier management operations.
 * Provides business logic for supplier management, performance tracking, and relationship management.
 */
public interface SupplierService {

    // Basic CRUD Operations
    Supplier createSupplier(Supplier supplier);
    Supplier updateSupplier(Long supplierId, Supplier supplier);
    void deleteSupplier(Long supplierId);
    Optional<Supplier> getSupplierById(Long supplierId);
    Optional<Supplier> getSupplierByName(String supplierName);
    Optional<Supplier> getSupplierByCode(String supplierCode);
    List<Supplier> getAllSuppliers();
    Page<Supplier> getAllSuppliers(Pageable pageable);

    // Status-based Operations
    List<Supplier> getSuppliersByStatus(SupplierStatus status);
    Page<Supplier> getSuppliersByStatus(SupplierStatus status, Pageable pageable);
    void updateSupplierStatus(Long supplierId, SupplierStatus status);
    void activateSupplier(Long supplierId);
    void deactivateSupplier(Long supplierId);
    void suspendSupplier(Long supplierId);
    void blacklistSupplier(Long supplierId);

    // Search and Filter Operations
    List<Supplier> searchSuppliersByName(String supplierName);
    List<Supplier> searchSuppliersByContactPerson(String contactPerson);
    Page<Supplier> searchSuppliers(String searchTerm, Pageable pageable);
    List<Supplier> getSuppliersByLocation(String city, String state, String country);
    List<Supplier> getSuppliersByPaymentTerms(String paymentTerms);
    List<Supplier> getSuppliersByRatingRange(BigDecimal minRating, BigDecimal maxRating);
    Page<Supplier> searchSuppliersAdvanced(String name, String contactPerson, String email, 
                                         String phone, String city, String state, String country,
                                         SupplierStatus status, Pageable pageable);

    // Performance and Rating Operations
    void updateSupplierRating(Long supplierId, BigDecimal newRating);
    void addSupplierReview(Long supplierId, BigDecimal rating, String review, String reviewerId);
    List<Object> getSupplierReviews(Long supplierId);
    BigDecimal getSupplierAverageRating(Long supplierId);
    List<Supplier> getTopRatedSuppliers(int limit);
    List<Supplier> getLowRatedSuppliers(int limit);
    List<Supplier> getSuppliersNeedingReview();

    // Financial Operations
    BigDecimal getSupplierTotalSpend(Long supplierId, LocalDateTime startDate, LocalDateTime endDate);
    BigDecimal getSupplierAverageOrderValue(Long supplierId);
    int getSupplierOrderCount(Long supplierId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getSupplierFinancialStats(Long supplierId, LocalDateTime startDate, LocalDateTime endDate);
    List<Supplier> getSuppliersBySpendRange(BigDecimal minSpend, BigDecimal maxSpend);
    List<Supplier> getTopSpendingSuppliers(int limit);

    // Product-related Operations
    long getProductCountBySupplier(Long supplierId);
    long getActiveProductCountBySupplier(Long supplierId);
    List<Object> getSupplierProductStatistics(Long supplierId);
    List<Supplier> getSuppliersWithProducts();
    List<Supplier> getSuppliersWithoutProducts();
    List<Supplier> getSuppliersWithLowStockProducts(int threshold);

    // Contact and Communication Operations
    void updateSupplierContact(Long supplierId, String contactPerson, String email, String phone);
    void addSupplierContact(Long supplierId, String contactPerson, String email, String phone, String role);
    void removeSupplierContact(Long supplierId, String contactPerson);
    List<Object> getSupplierContacts(Long supplierId);
    void sendSupplierNotification(Long supplierId, String subject, String message);

    // Address and Location Operations
    void updateSupplierAddress(Long supplierId, String address, String city, String state, String country, String postalCode);
    List<Supplier> getSuppliersByDistance(String referenceCity, double maxDistanceKm);
    List<Supplier> getSuppliersByRegion(String region);
    List<Object> getSupplierLocationStats();

    // Contract and Agreement Operations
    void createSupplierContract(Long supplierId, String contractNumber, LocalDateTime startDate, 
                              LocalDateTime endDate, String terms, BigDecimal value);
    void updateSupplierContract(Long supplierId, String contractNumber, LocalDateTime endDate, String terms);
    void terminateSupplierContract(Long supplierId, String contractNumber, String reason);
    List<Object> getSupplierContracts(Long supplierId);
    List<Object> getExpiringContracts(int daysThreshold);

    // Bulk Operations
    List<Supplier> createSuppliers(List<Supplier> suppliers);
    void deleteSuppliers(List<Long> supplierIds);
    void updateSupplierStatuses(List<Long> supplierIds, SupplierStatus status);
    void updateSupplierRatings(List<Long> supplierIds, BigDecimal newRating);
    void assignSuppliersToRegion(List<Long> supplierIds, String region);

    // Analytics and Statistics Operations
    long getTotalSupplierCount();
    long getActiveSupplierCount();
    long getInactiveSupplierCount();
    long getSuspendedSupplierCount();
    long getBlacklistedSupplierCount();
    long getSuppliersByStatusCount(SupplierStatus status);
    BigDecimal getAverageSupplierRating();
    BigDecimal getTotalSupplierSpend(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getSupplierCreationStats(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getSupplierStatusDistribution();
    List<Object> getSupplierRatingDistribution();
    List<Object> getSupplierLocationDistribution();
    List<Object> getSupplierPerformanceStats(LocalDateTime startDate, LocalDateTime endDate);

    // Business Logic Operations
    boolean isSupplierActive(Long supplierId);
    boolean isSupplierBlacklisted(Long supplierId);
    boolean canSupplierBeDeleted(Long supplierId);
    boolean canSupplierBeSuspended(Long supplierId);
    void validateSupplierData(Supplier supplier);
    void checkSupplierPermissions(Long supplierId, String operation);
    boolean canUserAccessSupplier(Long supplierId, String resourceType, Long resourceId);

    // Performance Monitoring Operations
    boolean isSupplierPerformingWell(Long supplierId);
    boolean isSupplierMeetingDeadlines(Long supplierId);
    boolean isSupplierQualityAcceptable(Long supplierId);
    List<String> getSupplierPerformanceIssues(Long supplierId);
    void flagSupplierPerformanceIssue(Long supplierId, String issue, String severity);

    // Audit and History Operations
    void logSupplierActivity(Long supplierId, String action, String details, String userId);
    List<Object> getSupplierAuditLogs(Long supplierId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getSupplierChangeHistory(Long supplierId);
    List<Object> getSupplierPerformanceHistory(Long supplierId);

    // Performance and Optimization Operations
    List<Supplier> getRecentlyAddedSuppliers(int limit);
    List<Supplier> getMostUsedSuppliers(int limit);
    List<Supplier> getSuppliersNeedingAttention();
    List<Supplier> getSuppliersWithExpiringContracts(int daysThreshold);
    void optimizeSupplierRelationships();

    // Import/Export Operations
    List<Supplier> importSuppliersFromCsv(String csvContent);
    String exportSuppliersToCsv(List<Long> supplierIds);
    List<Supplier> importSuppliersFromJson(String jsonContent);
    String exportSuppliersToJson(List<Long> supplierIds);
    String exportSupplierPerformanceReport(Long supplierId, LocalDateTime startDate, LocalDateTime endDate);

    // Notification Operations
    void sendSupplierCreationNotification(Long supplierId);
    void sendSupplierUpdateNotification(Long supplierId);
    void sendSupplierDeletionNotification(Long supplierId);
    void sendSupplierStatusChangeNotification(Long supplierId, SupplierStatus oldStatus, SupplierStatus newStatus);
    void sendSupplierPerformanceAlert(Long supplierId, String alertType, String message);
    void sendContractExpirationNotification(Long supplierId, String contractNumber, int daysUntilExpiry);

    // Data Validation Operations
    boolean isValidSupplierName(String supplierName);
    boolean isValidSupplierCode(String supplierCode);
    boolean isValidSupplierEmail(String email);
    boolean isValidSupplierPhone(String phone);
    boolean isValidSupplierRating(BigDecimal rating);
    void validateSupplierName(String supplierName);
    void validateSupplierCode(String supplierCode);
    void validateSupplierEmail(String email);
    void validateSupplierPhone(String phone);
    void validateSupplierRating(BigDecimal rating);

    // Health Check Operations
    boolean isServiceHealthy();
    long getDatabaseConnectionCount();
    double getAverageResponseTime();
    List<String> getServiceStatus();
    long getSupplierCacheSize();
    double getSupplierCacheHitRate();
    boolean isSupplierDataConsistent();
    List<String> getSupplierDataIssues();
} 