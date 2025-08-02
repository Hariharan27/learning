package com.inventory.notificationservice.repository;

import com.inventory.notificationservice.entity.NotificationTemplate;
import com.inventory.notificationservice.entity.NotificationChannel;
import com.inventory.notificationservice.entity.NotificationType;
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
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

    // Basic CRUD Operations
    Optional<NotificationTemplate> findByName(String name);
    boolean existsByName(String name);
    Optional<NotificationTemplate> findByTemplateId(String templateId);
    boolean existsByTemplateId(String templateId);

    // Type-based Queries
    List<NotificationTemplate> findByNotificationType(NotificationType notificationType);
    Page<NotificationTemplate> findByNotificationType(NotificationType notificationType, Pageable pageable);
    List<NotificationTemplate> findByNotificationTypeIn(List<NotificationType> notificationTypes);

    // Channel-based Queries
    List<NotificationTemplate> findByChannel(NotificationChannel channel);
    Page<NotificationTemplate> findByChannel(NotificationChannel channel, Pageable pageable);
    List<NotificationTemplate> findByChannelIn(List<NotificationChannel> channels);

    // Language-based Queries
    List<NotificationTemplate> findByLanguage(String language);
    Page<NotificationTemplate> findByLanguage(String language, Pageable pageable);
    List<NotificationTemplate> findByLanguageIn(List<String> languages);

    // Active/Inactive Queries
    List<NotificationTemplate> findByIsActiveTrue();
    List<NotificationTemplate> findByIsActiveFalse();
    Page<NotificationTemplate> findByIsActive(Boolean isActive, Pageable pageable);

    // Version-based Queries
    List<NotificationTemplate> findByVersion(String version);
    List<NotificationTemplate> findByVersionGreaterThan(String version);
    List<NotificationTemplate> findByVersionLessThan(String version);

    // Category-based Queries
    List<NotificationTemplate> findByCategory(String category);
    Page<NotificationTemplate> findByCategory(String category, Pageable pageable);
    List<NotificationTemplate> findByCategoryIn(List<String> categories);

    // Date Range Queries
    List<NotificationTemplate> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    Page<NotificationTemplate> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    List<NotificationTemplate> findByCreatedAtAfter(LocalDateTime date);
    List<NotificationTemplate> findByCreatedAtBefore(LocalDateTime date);

    // Updated Date Queries
    List<NotificationTemplate> findByUpdatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    List<NotificationTemplate> findByUpdatedAtAfter(LocalDateTime date);
    List<NotificationTemplate> findByUpdatedAtBefore(LocalDateTime date);

    // Combined Queries
    List<NotificationTemplate> findByNotificationTypeAndChannel(NotificationType notificationType, NotificationChannel channel);
    List<NotificationTemplate> findByNotificationTypeAndLanguage(NotificationType notificationType, String language);
    List<NotificationTemplate> findByChannelAndLanguage(NotificationChannel channel, String language);
    List<NotificationTemplate> findByNotificationTypeAndChannelAndLanguage(NotificationType notificationType, NotificationChannel channel, String language);

    // Advanced Search Queries
    @Query("SELECT nt FROM NotificationTemplate nt WHERE " +
           "(:name IS NULL OR nt.name LIKE %:name%) AND " +
           "(:notificationType IS NULL OR nt.notificationType = :notificationType) AND " +
           "(:channel IS NULL OR nt.channel = :channel) AND " +
           "(:language IS NULL OR nt.language = :language) AND " +
           "(:category IS NULL OR nt.category = :category) AND " +
           "(:isActive IS NULL OR nt.isActive = :isActive) AND " +
           "(:version IS NULL OR nt.version = :version)")
    Page<NotificationTemplate> findTemplatesByCriteria(
            @Param("name") String name,
            @Param("notificationType") NotificationType notificationType,
            @Param("channel") NotificationChannel channel,
            @Param("language") String language,
            @Param("category") String category,
            @Param("isActive") Boolean isActive,
            @Param("version") String version,
            Pageable pageable);

    // Statistics Queries
    @Query("SELECT COUNT(nt) FROM NotificationTemplate nt WHERE nt.notificationType = :notificationType")
    long countByNotificationType(@Param("notificationType") NotificationType notificationType);

    @Query("SELECT COUNT(nt) FROM NotificationTemplate nt WHERE nt.channel = :channel")
    long countByChannel(@Param("channel") NotificationChannel channel);

    @Query("SELECT COUNT(nt) FROM NotificationTemplate nt WHERE nt.language = :language")
    long countByLanguage(@Param("language") String language);

    @Query("SELECT COUNT(nt) FROM NotificationTemplate nt WHERE nt.isActive = :isActive")
    long countByIsActive(@Param("isActive") Boolean isActive);

    @Query("SELECT COUNT(nt) FROM NotificationTemplate nt WHERE nt.createdAt BETWEEN :startDate AND :endDate")
    long countByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Performance Queries
    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.isActive = true ORDER BY nt.name ASC")
    List<NotificationTemplate> findAllActiveTemplates();

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.isActive = true AND nt.notificationType = :notificationType ORDER BY nt.name ASC")
    List<NotificationTemplate> findActiveTemplatesByType(@Param("notificationType") NotificationType notificationType);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.isActive = true AND nt.channel = :channel ORDER BY nt.name ASC")
    List<NotificationTemplate> findActiveTemplatesByChannel(@Param("channel") NotificationChannel channel);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.isActive = true AND nt.language = :language ORDER BY nt.name ASC")
    List<NotificationTemplate> findActiveTemplatesByLanguage(@Param("language") String language);

    // Business Logic Queries
    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.isActive = true AND nt.notificationType = :notificationType AND nt.channel = :channel AND nt.language = :language")
    Optional<NotificationTemplate> findActiveTemplateByTypeChannelAndLanguage(
            @Param("notificationType") NotificationType notificationType,
            @Param("channel") NotificationChannel channel,
            @Param("language") String language);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.isActive = true AND nt.name = :name AND nt.version = :version")
    Optional<NotificationTemplate> findActiveTemplateByNameAndVersion(@Param("name") String name, @Param("version") String version);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.isActive = true AND nt.category = :category ORDER BY nt.name ASC")
    List<NotificationTemplate> findActiveTemplatesByCategory(@Param("category") String category);

    // Audit Queries
    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.updatedAt BETWEEN :startDate AND :endDate ORDER BY nt.updatedAt DESC")
    List<NotificationTemplate> findRecentlyUpdatedTemplates(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.createdAt >= :since ORDER BY nt.createdAt DESC")
    List<NotificationTemplate> findRecentlyCreatedTemplates(@Param("since") LocalDateTime since);

    // Version Management Queries
    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.name = :name ORDER BY nt.version DESC")
    List<NotificationTemplate> findTemplatesByNameOrderByVersion(@Param("name") String name);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.name = :name AND nt.isActive = true ORDER BY nt.version DESC")
    List<NotificationTemplate> findActiveTemplatesByNameOrderByVersion(@Param("name") String name);

    // Content Search Queries
    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.subject LIKE %:keyword% OR nt.content LIKE %:keyword%")
    List<NotificationTemplate> findByKeywordInContent(@Param("keyword") String keyword);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.subject LIKE %:keyword%")
    List<NotificationTemplate> findByKeywordInSubject(@Param("keyword") String keyword);

    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.content LIKE %:keyword%")
    List<NotificationTemplate> findByKeywordInBody(@Param("keyword") String keyword);
} 