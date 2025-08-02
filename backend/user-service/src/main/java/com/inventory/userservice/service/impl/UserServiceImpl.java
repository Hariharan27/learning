package com.inventory.userservice.service.impl;

import com.inventory.userservice.entity.User;
import com.inventory.userservice.entity.UserAuditLog;
import com.inventory.userservice.entity.UserRole;
import com.inventory.userservice.entity.UserSession;
import com.inventory.userservice.repository.UserAuditLogRepository;
import com.inventory.userservice.repository.UserRepository;
import com.inventory.userservice.repository.UserSessionRepository;
import com.inventory.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Implementation of UserService interface.
 * Provides business logic for user authentication, authorization, and management.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSessionRepository userSessionRepository;

    @Autowired
    private UserAuditLogRepository userAuditLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Password validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$");

    // Basic CRUD Operations
    @Override
    public User createUser(User user) {
        validateUserData(user);
        
        // Check if username and email are available
        if (!isUsernameAvailable(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());
        }
        if (!isEmailAvailable(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());
        }

        // Encode password
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        
        // Log the creation
        logUserActivity(savedUser.getId(), "USER_CREATED", "User account created", null, null);
        
        return savedUser;
    }

    @Override
    public User updateUser(Long userId, User user) {
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // Update fields
        if (user.getFirstName() != null) existingUser.setFirstName(user.getFirstName());
        if (user.getLastName() != null) existingUser.setLastName(user.getLastName());
        if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail())) {
            if (!isEmailAvailable(user.getEmail())) {
                throw new IllegalArgumentException("Email already exists: " + user.getEmail());
            }
            existingUser.setEmail(user.getEmail());
        }
        if (user.getRole() != null) existingUser.setRole(user.getRole());
        
        existingUser.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(existingUser);
        
        // Log the update
        logUserActivity(userId, "USER_UPDATED", "User profile updated", null, null);
        
        return updatedUser;
    }

    @Override
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        // Invalidate all sessions
        invalidateAllUserSessions(userId);
        
        // Log the deletion
        logUserActivity(userId, "USER_DELETED", "User account deleted", null, null);
        
        userRepository.delete(user);
    }

    @Override
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    // Authentication Operations
    @Override
    public User authenticateUser(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!user.getIsActive()) {
            throw new IllegalArgumentException("User account is inactive");
        }

        if (!validatePassword(password, user.getPasswordHash())) {
            // Log failed login attempt
            logUserActivity(user.getId(), "LOGIN_FAILED", "Failed login attempt", null, null);
            throw new IllegalArgumentException("Invalid username or password");
        }

        // Update last login
        updateLastLogin(user.getId());
        
        // Log successful login
        logUserActivity(user.getId(), "LOGIN_SUCCESS", "User logged in successfully", null, null);
        
        return user;
    }

    @Override
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean isUserActive(Long userId) {
        return userRepository.findById(userId)
                .map(User::getIsActive)
                .orElse(false);
    }

    @Override
    public void updateLastLogin(Long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);
        });
    }

    // Role-based Operations
    @Override
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    @Override
    public Page<User> getUsersByRole(UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }

    @Override
    public void assignRole(Long userId, UserRole role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setRole(role);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        logUserActivity(userId, "ROLE_ASSIGNED", "Role assigned: " + role, null, null);
    }

    @Override
    public void removeRole(Long userId, UserRole role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        if (user.getRole() == role) {
            user.setRole(UserRole.USER); // Default role
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
            
            logUserActivity(userId, "ROLE_REMOVED", "Role removed: " + role, null, null);
        }
    }

    @Override
    public boolean hasRole(Long userId, UserRole role) {
        return userRepository.findById(userId)
                .map(user -> user.getRole() == role)
                .orElse(false);
    }

    @Override
    public List<UserRole> getUserRoles(Long userId) {
        return userRepository.findById(userId)
                .map(user -> List.of(user.getRole()))
                .orElse(List.of());
    }

    // Search and Filter Operations
    @Override
    public List<User> searchUsersByUsername(String username) {
        return userRepository.findByUsernameContainingIgnoreCase(username);
    }

    @Override
    public List<User> searchUsersByEmail(String email) {
        return userRepository.findByEmailContainingIgnoreCase(email);
    }

    @Override
    public List<User> searchUsersByName(String firstName, String lastName) {
        return userRepository.findByFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(firstName, lastName);
    }

    @Override
    public Page<User> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                searchTerm, searchTerm, searchTerm, searchTerm, pageable);
    }

    @Override
    public List<User> getUsersByStatus(boolean isActive) {
        return userRepository.findByIsActive(isActive);
    }

    @Override
    public Page<User> getUsersByStatus(boolean isActive, Pageable pageable) {
        return userRepository.findByIsActive(isActive, pageable);
    }

    // Account Management Operations
    @Override
    public void activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setIsActive(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        logUserActivity(userId, "USER_ACTIVATED", "User account activated", null, null);
    }

    @Override
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setIsActive(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Invalidate all sessions
        invalidateAllUserSessions(userId);
        
        logUserActivity(userId, "USER_DEACTIVATED", "User account deactivated", null, null);
    }

    @Override
    public void lockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setIsActive(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Invalidate all sessions
        invalidateAllUserSessions(userId);
        
        logUserActivity(userId, "USER_LOCKED", "User account locked", null, null);
    }

    @Override
    public void unlockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        user.setIsActive(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        logUserActivity(userId, "USER_UNLOCKED", "User account unlocked", null, null);
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        validatePasswordStrength(newPassword);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Invalidate all sessions
        invalidateAllUserSessions(userId);
        
        logUserActivity(userId, "PASSWORD_RESET", "Password reset", null, null);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        if (!validatePassword(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        validatePasswordStrength(newPassword);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Invalidate all sessions except current
        invalidateAllUserSessions(userId);
        
        logUserActivity(userId, "PASSWORD_CHANGED", "Password changed", null, null);
    }

    // Session Management Operations
    @Override
    public void createUserSession(Long userId, String sessionToken, String ipAddress, String userAgent) {
        UserSession session = UserSession.builder()
                .user(userRepository.findById(userId).orElse(null))
                .sessionToken(sessionToken)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .lastAccessedAt(LocalDateTime.now())
                .build();
        
        userSessionRepository.save(session);
    }

    @Override
    public void invalidateUserSession(String sessionToken) {
        userSessionRepository.findBySessionToken(sessionToken).ifPresent(session -> {
            session.setIsActive(false);
            session.setUpdatedAt(LocalDateTime.now());
            userSessionRepository.save(session);
        });
    }

    @Override
    public void invalidateAllUserSessions(Long userId) {
        List<UserSession> sessions = userSessionRepository.findByUserIdAndIsActiveTrue(userId);
        sessions.forEach(session -> {
            session.setIsActive(false);
            session.setUpdatedAt(LocalDateTime.now());
        });
        userSessionRepository.saveAll(sessions);
    }

    @Override
    public boolean isSessionValid(String sessionToken) {
        return userSessionRepository.findBySessionTokenAndIsActiveTrue(sessionToken).isPresent();
    }

    // Audit and Security Operations
    @Override
    public void logUserActivity(Long userId, String action, String details, String ipAddress, String userAgent) {
        UserAuditLog auditLog = UserAuditLog.builder()
                .user(userRepository.findById(userId).orElse(null))
                .action(action)
                .details(details)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .createdAt(LocalDateTime.now())
                .build();
        
        userAuditLogRepository.save(auditLog);
    }

    @Override
    public List<Object> getUserAuditLogs(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        return userAuditLogRepository.findByUserIdAndCreatedAtBetween(userId, startDate, endDate)
                .stream()
                .map(log -> Map.of(
                    "id", log.getId(),
                    "action", log.getAction(),
                    "details", log.getDetails(),
                    "ipAddress", log.getIpAddress(),
                    "userAgent", log.getUserAgent(),
                    "createdAt", log.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<Object> getSystemAuditLogs(LocalDateTime startDate, LocalDateTime endDate) {
        return userAuditLogRepository.findByCreatedAtBetween(startDate, endDate)
                .stream()
                .map(log -> Map.of(
                    "id", log.getId(),
                    "userId", log.getUser() != null ? log.getUser().getId() : null,
                    "action", log.getAction(),
                    "details", log.getDetails(),
                    "ipAddress", log.getIpAddress(),
                    "userAgent", log.getUserAgent(),
                    "createdAt", log.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    // Statistics and Analytics Operations
    @Override
    public long getTotalUserCount() {
        return userRepository.count();
    }

    @Override
    public long getActiveUserCount() {
        return userRepository.countByIsActiveTrue();
    }

    @Override
    public long getInactiveUserCount() {
        return userRepository.countByIsActiveFalse();
    }

    @Override
    public long getUsersByRoleCount(UserRole role) {
        return userRepository.countByRole(role);
    }

    @Override
    public List<Object> getUserRegistrationStats(LocalDateTime startDate, LocalDateTime endDate) {
        return userRepository.findByCreatedAtBetween(startDate, endDate)
                .stream()
                .collect(Collectors.groupingBy(
                    user -> user.getCreatedAt().toLocalDate(),
                    Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(entry -> Map.of("date", entry.getKey(), "count", entry.getValue()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Object> getUserLoginStats(LocalDateTime startDate, LocalDateTime endDate) {
        return userAuditLogRepository.findByActionAndCreatedAtBetween("LOGIN_SUCCESS", startDate, endDate)
                .stream()
                .collect(Collectors.groupingBy(
                    log -> log.getCreatedAt().toLocalDate(),
                    Collectors.counting()
                ))
                .entrySet()
                .stream()
                .map(entry -> Map.of("date", entry.getKey(), "count", entry.getValue()))
                .collect(Collectors.toList());
    }

    // Business Logic Operations
    @Override
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    @Override
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    @Override
    public void validateUserData(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (user.getFirstName() == null || user.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (user.getLastName() == null || user.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }

        validateEmailFormat(user.getEmail());
        validatePasswordStrength(user.getPasswordHash());
        validateUsername(user.getUsername());
    }

    @Override
    public void checkUserPermissions(Long userId, String operation) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        if (!user.getIsActive()) {
            throw new IllegalArgumentException("User account is inactive");
        }
        
        // Add role-based permission checks here
        if (operation.equals("ADMIN_OPERATION") && user.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Insufficient permissions for admin operation");
        }
    }

    @Override
    public boolean canUserAccessResource(Long userId, String resourceType, Long resourceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        if (!user.getIsActive()) {
            return false;
        }
        
        // Add resource-specific access control logic here
        if (user.getRole() == UserRole.ADMIN) {
            return true; // Admin can access everything
        }
        
        // Add more specific resource access logic based on resourceType and resourceId
        return true; // Default to true for now
    }

    // Bulk Operations
    @Override
    public List<User> createUsers(List<User> users) {
        users.forEach(this::validateUserData);
        return userRepository.saveAll(users);
    }

    @Override
    public void deleteUsers(List<Long> userIds) {
        userRepository.deleteAllById(userIds);
    }

    @Override
    public void activateUsers(List<Long> userIds) {
        List<User> users = userRepository.findAllById(userIds);
        users.forEach(user -> {
            user.setIsActive(true);
            user.setUpdatedAt(LocalDateTime.now());
        });
        userRepository.saveAll(users);
    }

    @Override
    public void deactivateUsers(List<Long> userIds) {
        List<User> users = userRepository.findAllById(userIds);
        users.forEach(user -> {
            user.setIsActive(false);
            user.setUpdatedAt(LocalDateTime.now());
        });
        userRepository.saveAll(users);
    }

    @Override
    public void assignRoleToUsers(List<Long> userIds, UserRole role) {
        List<User> users = userRepository.findAllById(userIds);
        users.forEach(user -> {
            user.setRole(role);
            user.setUpdatedAt(LocalDateTime.now());
        });
        userRepository.saveAll(users);
    }

    // Notification Operations (placeholder implementations)
    @Override
    public void sendPasswordResetEmail(String email) {
        // Implementation would integrate with notification service
        logUserActivity(null, "PASSWORD_RESET_EMAIL_SENT", "Password reset email sent to: " + email, null, null);
    }

    @Override
    public void sendAccountActivationEmail(String email) {
        // Implementation would integrate with notification service
        logUserActivity(null, "ACTIVATION_EMAIL_SENT", "Activation email sent to: " + email, null, null);
    }

    @Override
    public void sendAccountLockedNotification(String email) {
        // Implementation would integrate with notification service
        logUserActivity(null, "ACCOUNT_LOCKED_NOTIFICATION", "Account locked notification sent to: " + email, null, null);
    }

    @Override
    public void sendSecurityAlert(String email, String alertType, String details) {
        // Implementation would integrate with notification service
        logUserActivity(null, "SECURITY_ALERT", "Security alert sent: " + alertType + " - " + details, null, null);
    }

    // Data Validation Operations
    @Override
    public boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    @Override
    public boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    @Override
    public boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    @Override
    public void validatePasswordStrength(String password) {
        if (!isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long and contain at least one digit, one lowercase letter, one uppercase letter, and one special character");
        }
    }

    @Override
    public void validateEmailFormat(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }
    }

    // Health Check Operations
    @Override
    public boolean isServiceHealthy() {
        try {
            userRepository.count();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public long getDatabaseConnectionCount() {
        // Implementation would depend on the database connection pool
        return 0;
    }

    @Override
    public double getAverageResponseTime() {
        // Implementation would track response times
        return 0.0;
    }

    @Override
    public List<String> getServiceStatus() {
        List<String> status = new ArrayList<>();
        status.add("Service: " + (isServiceHealthy() ? "HEALTHY" : "UNHEALTHY"));
        status.add("Total Users: " + getTotalUserCount());
        status.add("Active Users: " + getActiveUserCount());
        return status;
    }
} 