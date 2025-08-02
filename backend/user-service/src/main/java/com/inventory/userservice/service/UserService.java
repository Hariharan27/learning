package com.inventory.userservice.service;

import com.inventory.userservice.entity.User;
import com.inventory.userservice.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for User management operations.
 * Provides business logic for user authentication, authorization, and management.
 */
public interface UserService {

    // Basic CRUD Operations
    User createUser(User user);
    User updateUser(Long userId, User user);
    void deleteUser(Long userId);
    Optional<User> getUserById(Long userId);
    Optional<User> getUserByUsername(String username);
    Optional<User> getUserByEmail(String email);
    List<User> getAllUsers();
    Page<User> getAllUsers(Pageable pageable);

    // Authentication Operations
    User authenticateUser(String username, String password);
    boolean validatePassword(String rawPassword, String encodedPassword);
    String encodePassword(String rawPassword);
    boolean isUserActive(Long userId);
    void updateLastLogin(Long userId);

    // Role-based Operations
    List<User> getUsersByRole(UserRole role);
    Page<User> getUsersByRole(UserRole role, Pageable pageable);
    void assignRole(Long userId, UserRole role);
    void removeRole(Long userId, UserRole role);
    boolean hasRole(Long userId, UserRole role);
    List<UserRole> getUserRoles(Long userId);

    // Search and Filter Operations
    List<User> searchUsersByUsername(String username);
    List<User> searchUsersByEmail(String email);
    List<User> searchUsersByName(String firstName, String lastName);
    Page<User> searchUsers(String searchTerm, Pageable pageable);
    List<User> getUsersByStatus(boolean isActive);
    Page<User> getUsersByStatus(boolean isActive, Pageable pageable);

    // Account Management Operations
    void activateUser(Long userId);
    void deactivateUser(Long userId);
    void lockUser(Long userId);
    void unlockUser(Long userId);
    void resetPassword(Long userId, String newPassword);
    void changePassword(Long userId, String oldPassword, String newPassword);

    // Session Management Operations
    void createUserSession(Long userId, String sessionToken, String ipAddress, String userAgent);
    void invalidateUserSession(String sessionToken);
    void invalidateAllUserSessions(Long userId);
    boolean isSessionValid(String sessionToken);

    // Audit and Security Operations
    void logUserActivity(Long userId, String action, String details, String ipAddress, String userAgent);
    List<Object> getUserAuditLogs(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getSystemAuditLogs(LocalDateTime startDate, LocalDateTime endDate);

    // Statistics and Analytics Operations
    long getTotalUserCount();
    long getActiveUserCount();
    long getInactiveUserCount();
    long getUsersByRoleCount(UserRole role);
    List<Object> getUserRegistrationStats(LocalDateTime startDate, LocalDateTime endDate);
    List<Object> getUserLoginStats(LocalDateTime startDate, LocalDateTime endDate);

    // Business Logic Operations
    boolean isUsernameAvailable(String username);
    boolean isEmailAvailable(String email);
    void validateUserData(User user);
    void checkUserPermissions(Long userId, String operation);
    boolean canUserAccessResource(Long userId, String resourceType, Long resourceId);

    // Bulk Operations
    List<User> createUsers(List<User> users);
    void deleteUsers(List<Long> userIds);
    void activateUsers(List<Long> userIds);
    void deactivateUsers(List<Long> userIds);
    void assignRoleToUsers(List<Long> userIds, UserRole role);

    // Notification Operations
    void sendPasswordResetEmail(String email);
    void sendAccountActivationEmail(String email);
    void sendAccountLockedNotification(String email);
    void sendSecurityAlert(String email, String alertType, String details);

    // Data Validation Operations
    boolean isValidEmail(String email);
    boolean isValidPassword(String password);
    boolean isValidUsername(String username);
    void validatePasswordStrength(String password);
    void validateEmailFormat(String email);

    // Health Check Operations
    boolean isServiceHealthy();
    long getDatabaseConnectionCount();
    double getAverageResponseTime();
    List<String> getServiceStatus();
} 