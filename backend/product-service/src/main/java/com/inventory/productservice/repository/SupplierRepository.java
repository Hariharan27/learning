package com.inventory.productservice.repository;

import com.inventory.productservice.entity.Supplier;
import com.inventory.productservice.entity.SupplierStatus;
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
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    // Basic CRUD operations
    Optional<Supplier> findByName(String name);
    Optional<Supplier> findByEmail(String email);
    Optional<Supplier> findByNameAndStatus(String name, SupplierStatus status);

    // Search operations
    @Query("SELECT s FROM Supplier s WHERE " +
           "(:name IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:email IS NULL OR LOWER(s.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:country IS NULL OR LOWER(s.country) LIKE LOWER(CONCAT('%', :country, '%')))")
    Page<Supplier> findSuppliersByCriteria(
            @Param("name") String name,
            @Param("email") String email,
            @Param("status") SupplierStatus status,
            @Param("country") String country,
            Pageable pageable
    );

    // Status-based queries
    List<Supplier> findByStatus(SupplierStatus status);
    long countByStatus(SupplierStatus status);

    // Location-based queries
    List<Supplier> findByCountry(String country);
    List<Supplier> findByCountryAndStatus(String country, SupplierStatus status);
    List<Supplier> findByCity(String city);
    List<Supplier> findByState(String state);

    // Contact-based queries
    List<Supplier> findByContactPersonContainingIgnoreCase(String contactPerson);
    Optional<Supplier> findByEmailAndStatus(String email, SupplierStatus status);

    // Full-text search (PostgreSQL specific)
    @Query(value = "SELECT * FROM suppliers WHERE " +
           "to_tsvector('english', name || ' ' || COALESCE(description, '') || ' ' || contact_person || ' ' || COALESCE(address, '')) @@ plainto_tsquery('english', :searchTerm) " +
           "AND status = 'ACTIVE'", nativeQuery = true)
    List<Supplier> searchSuppliersByFullText(@Param("searchTerm") String searchTerm);

    // Statistics queries
    @Query("SELECT COUNT(s) FROM Supplier s WHERE s.createdAt >= :startDate AND s.createdAt < :endDate")
    long countSuppliersCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT s.status, COUNT(s) FROM Supplier s GROUP BY s.status")
    List<Object[]> countSuppliersByStatus();

    @Query("SELECT s.country, COUNT(s) FROM Supplier s GROUP BY s.country")
    List<Object[]> countSuppliersByCountry();

    @Query("SELECT s.city, COUNT(s) FROM Supplier s WHERE s.city IS NOT NULL GROUP BY s.city")
    List<Object[]> countSuppliersByCity();

    // Performance queries
    @Query("SELECT s FROM Supplier s WHERE s.createdAt >= :since ORDER BY s.createdAt DESC")
    List<Supplier> findSuppliersCreatedSince(@Param("since") LocalDateTime since);

    @Query("SELECT s FROM Supplier s WHERE s.updatedAt >= :since ORDER BY s.updatedAt DESC")
    List<Supplier> findSuppliersUpdatedSince(@Param("since") LocalDateTime since);

    // Bulk operations
    @Query("UPDATE Supplier s SET s.status = :status WHERE s.id IN :supplierIds")
    void updateStatusByIds(@Param("supplierIds") List<Long> supplierIds, @Param("status") SupplierStatus status);

    @Query("UPDATE Supplier s SET s.rating = :rating WHERE s.id = :supplierId")
    void updateRating(@Param("supplierId") Long supplierId, @Param("rating") Integer rating);

    // Existence checks
    boolean existsByName(String name);
    boolean existsByEmail(String email);
    boolean existsByNameAndIdNot(String name, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);

    // Rating-based queries
    List<Supplier> findByRatingGreaterThanEqual(Integer rating);
    List<Supplier> findByRatingBetween(Integer minRating, Integer maxRating);

    @Query("SELECT s FROM Supplier s WHERE s.rating IS NOT NULL ORDER BY s.rating DESC LIMIT :limit")
    List<Supplier> findTopRatedSuppliers(@Param("limit") int limit);

    // Credit limit queries
    List<Supplier> findByCreditLimitGreaterThan(Double creditLimit);
    List<Supplier> findByCreditLimitBetween(Double minCreditLimit, Double maxCreditLimit);

    // Payment terms queries
    List<Supplier> findByPaymentTerms(String paymentTerms);
    List<Supplier> findByPaymentTermsContainingIgnoreCase(String paymentTerms);

    // Tax ID queries
    List<Supplier> findByTaxId(String taxId);
    List<Supplier> findByTaxIdContainingIgnoreCase(String taxId);

    // Website queries
    List<Supplier> findByWebsiteContainingIgnoreCase(String website);

    // Recent suppliers
    @Query("SELECT s FROM Supplier s WHERE s.status = 'ACTIVE' ORDER BY s.createdAt DESC LIMIT :limit")
    List<Supplier> findRecentSuppliers(@Param("limit") int limit);

    // Suppliers by product count
    @Query("SELECT s FROM Supplier s LEFT JOIN s.products p WHERE s.status = 'ACTIVE' GROUP BY s ORDER BY COUNT(p) DESC LIMIT :limit")
    List<Supplier> findTopSuppliersByProductCount(@Param("limit") int limit);

    // Suppliers with product count
    @Query("SELECT s, COUNT(p) FROM Supplier s LEFT JOIN s.products p WHERE s.status = 'ACTIVE' GROUP BY s ORDER BY s.name ASC")
    List<Object[]> findSuppliersWithProductCount();

    // Geographic distribution
    @Query("SELECT s.country, s.state, s.city, COUNT(s) FROM Supplier s WHERE s.status = 'ACTIVE' GROUP BY s.country, s.state, s.city ORDER BY COUNT(s) DESC")
    List<Object[]> findSupplierGeographicDistribution();

    // Contact information queries
    @Query("SELECT s FROM Supplier s WHERE s.phone LIKE %:phone% OR s.fax LIKE %:phone%")
    List<Supplier> findByPhoneOrFaxContaining(@Param("phone") String phone);

    // Address-based queries
    @Query("SELECT s FROM Supplier s WHERE LOWER(s.address) LIKE LOWER(CONCAT('%', :address, '%'))")
    List<Supplier> findByAddressContainingIgnoreCase(@Param("address") String address);

    // Supplier performance metrics
    @Query("SELECT s FROM Supplier s WHERE s.rating IS NOT NULL AND s.rating >= :minRating ORDER BY s.rating DESC")
    List<Supplier> findHighPerformingSuppliers(@Param("minRating") Integer minRating);

    // Inactive suppliers
    @Query("SELECT s FROM Supplier s WHERE s.status != 'ACTIVE' ORDER BY s.updatedAt DESC")
    List<Supplier> findInactiveSuppliers();
} 