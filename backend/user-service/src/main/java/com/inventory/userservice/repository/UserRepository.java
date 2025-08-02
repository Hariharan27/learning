package com.inventory.userservice.repository;

import com.inventory.userservice.entity.User;
import com.inventory.userservice.entity.UserRole;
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
public interface UserRepository extends JpaRepository<User, Long> {

    // Basic CRUD operations
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByUsernameAndIsActiveTrue(String username);
    Optional<User> findByEmailAndIsActiveTrue(String email);

    // Search operations
    @Query("SELECT u FROM User u WHERE " +
           "(:username IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :username, '%'))) AND " +
           "(:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:role IS NULL OR u.role = :role) AND " +
           "(:isActive IS NULL OR u.isActive = :isActive)")
    Page<User> findUsersByCriteria(
            @Param("username") String username,
            @Param("email") String email,
            @Param("role") UserRole role,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );

    // Role-based queries
    List<User> findByRole(UserRole role);
    List<User> findByRoleAndIsActiveTrue(UserRole role);
    long countByRole(UserRole role);
    long countByRoleAndIsActiveTrue(UserRole role);

    // Active user queries
    List<User> findByIsActiveTrue();
    long countByIsActiveTrue();
    long countByIsActiveFalse();

    // Login-related queries
    List<User> findByLastLoginAtBefore(LocalDateTime date);
    List<User> findByLastLoginAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Email verification
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    // Performance queries
    @Query("SELECT u FROM User u WHERE u.createdAt >= :since")
    List<User> findUsersCreatedSince(@Param("since") LocalDateTime since);

    @Query("SELECT u FROM User u WHERE u.lastLoginAt IS NULL OR u.lastLoginAt < :since")
    List<User> findInactiveUsers(@Param("since") LocalDateTime since);

    // Custom search with full-text search (PostgreSQL specific)
    @Query(value = "SELECT * FROM users WHERE " +
           "to_tsvector('english', username || ' ' || first_name || ' ' || last_name || ' ' || email) @@ plainto_tsquery('english', :searchTerm) " +
           "AND is_active = true", nativeQuery = true)
    List<User> searchUsersByFullText(@Param("searchTerm") String searchTerm);

    // Statistics queries
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :startDate AND u.createdAt < :endDate")
    long countUsersCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();

    // Bulk operations
    @Query("UPDATE User u SET u.isActive = false WHERE u.id IN :userIds")
    void deactivateUsersByIds(@Param("userIds") List<Long> userIds);

    @Query("UPDATE User u SET u.lastLoginAt = :loginTime WHERE u.id = :userId")
    void updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);
} 