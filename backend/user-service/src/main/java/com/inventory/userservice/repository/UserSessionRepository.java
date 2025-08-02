package com.inventory.userservice.repository;

import com.inventory.userservice.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    // Basic CRUD operations
    Optional<UserSession> findBySessionToken(String sessionToken);
    Optional<UserSession> findBySessionTokenAndExpiresAtAfter(String sessionToken, LocalDateTime now);

    // User-based queries
    List<UserSession> findByUserId(Long userId);
    List<UserSession> findByUserIdAndExpiresAtAfter(Long userId, LocalDateTime now);
    long countByUserId(Long userId);

    // Expiration queries
    List<UserSession> findByExpiresAtBefore(LocalDateTime date);
    List<UserSession> findByExpiresAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Active sessions
    @Query("SELECT us FROM UserSession us WHERE us.expiresAt > :now")
    List<UserSession> findActiveSessions(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(us) FROM UserSession us WHERE us.expiresAt > :now")
    long countActiveSessions(@Param("now") LocalDateTime now);

    // Cleanup operations
    @Modifying
    @Query("DELETE FROM UserSession us WHERE us.expiresAt < :now")
    void deleteExpiredSessions(@Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM UserSession us WHERE us.user.id = :userId")
    void deleteAllSessionsByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM UserSession us WHERE us.sessionToken = :sessionToken")
    void deleteBySessionToken(@Param("sessionToken") String sessionToken);

    // Statistics queries
    @Query("SELECT COUNT(us) FROM UserSession us WHERE us.createdAt >= :startDate AND us.createdAt < :endDate")
    long countSessionsCreatedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT us.user.id, COUNT(us) FROM UserSession us GROUP BY us.user.id")
    List<Object[]> countSessionsByUser();

    // Performance queries
    @Query("SELECT us FROM UserSession us WHERE us.user.id = :userId ORDER BY us.createdAt DESC")
    List<UserSession> findRecentSessionsByUserId(@Param("userId") Long userId);

    // Session validation
    boolean existsBySessionToken(String sessionToken);
    boolean existsBySessionTokenAndExpiresAtAfter(String sessionToken, LocalDateTime now);
} 