package com.inventory.userservice.event.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inventory.userservice.entity.User;
import com.inventory.userservice.entity.UserRole;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * User Event DTO for user-related events in the User Service.
 * Extends base EventDTO with user-specific data and context.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserEventDTO extends EventDTO {

    private Long userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private UserRole role;
    private String status;
    private LocalDateTime userCreatedAt;
    private LocalDateTime userUpdatedAt;
    private String action;
    private String reason;
    private Map<String, Object> changes;
    private Map<String, Object> userData;

    public UserEventDTO() {
        super();
    }

    public UserEventDTO(String eventType, Long userId) {
        super(eventType, userId != null ? userId.toString() : null);
        this.userId = userId;
    }

    public UserEventDTO(String eventType, User user) {
        super(eventType, user != null ? user.getId().toString() : null);
        if (user != null) {
            this.userId = user.getId();
            this.username = user.getUsername();
            this.email = user.getEmail();
            this.firstName = user.getFirstName();
            this.lastName = user.getLastName();
            this.role = user.getRole();
            this.status = user.getStatus().name();
            this.userCreatedAt = user.getCreatedAt();
            this.userUpdatedAt = user.getUpdatedAt();
        }
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getUserCreatedAt() {
        return userCreatedAt;
    }

    public void setUserCreatedAt(LocalDateTime userCreatedAt) {
        this.userCreatedAt = userCreatedAt;
    }

    public LocalDateTime getUserUpdatedAt() {
        return userUpdatedAt;
    }

    public void setUserUpdatedAt(LocalDateTime userUpdatedAt) {
        this.userUpdatedAt = userUpdatedAt;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Map<String, Object> getChanges() {
        return changes;
    }

    public void setChanges(Map<String, Object> changes) {
        this.changes = changes;
    }

    public Map<String, Object> getUserData() {
        return userData;
    }

    public void setUserData(Map<String, Object> userData) {
        this.userData = userData;
    }

    /**
     * Add change information to track what was modified
     */
    public void addChange(String field, Object oldValue, Object newValue) {
        if (this.changes == null) {
            this.changes = new java.util.HashMap<>();
        }
        Map<String, Object> change = new java.util.HashMap<>();
        change.put("oldValue", oldValue);
        change.put("newValue", newValue);
        change.put("timestamp", LocalDateTime.now());
        this.changes.put(field, change);
    }

    /**
     * Add user data for additional context
     */
    public void addUserData(String key, Object value) {
        if (this.userData == null) {
            this.userData = new java.util.HashMap<>();
        }
        this.userData.put(key, value);
    }

    /**
     * Get user's full name
     */
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        } else if (firstName != null) {
            return firstName;
        } else if (lastName != null) {
            return lastName;
        }
        return username;
    }

    /**
     * Check if event has changes
     */
    public boolean hasChanges() {
        return changes != null && !changes.isEmpty();
    }

    /**
     * Check if event has user data
     */
    public boolean hasUserData() {
        return userData != null && !userData.isEmpty();
    }

    /**
     * Get change value for a specific field
     */
    public Map<String, Object> getChange(String field) {
        return changes != null ? (Map<String, Object>) changes.get(field) : null;
    }

    /**
     * Get user data value by key
     */
    public Object getUserDataValue(String key) {
        return userData != null ? userData.get(key) : null;
    }

    /**
     * Create user created event
     */
    public static UserEventDTO userCreated(User user) {
        UserEventDTO event = new UserEventDTO("USER_CREATED", user);
        event.setAction("CREATE");
        return event;
    }

    /**
     * Create user updated event
     */
    public static UserEventDTO userUpdated(User user, Map<String, Object> changes) {
        UserEventDTO event = new UserEventDTO("USER_UPDATED", user);
        event.setAction("UPDATE");
        event.setChanges(changes);
        return event;
    }

    /**
     * Create user deleted event
     */
    public static UserEventDTO userDeleted(User user, String reason) {
        UserEventDTO event = new UserEventDTO("USER_DELETED", user);
        event.setAction("DELETE");
        event.setReason(reason);
        return event;
    }

    /**
     * Create user activated event
     */
    public static UserEventDTO userActivated(User user) {
        UserEventDTO event = new UserEventDTO("USER_ACTIVATED", user);
        event.setAction("ACTIVATE");
        return event;
    }

    /**
     * Create user deactivated event
     */
    public static UserEventDTO userDeactivated(User user, String reason) {
        UserEventDTO event = new UserEventDTO("USER_DEACTIVATED", user);
        event.setAction("DEACTIVATE");
        event.setReason(reason);
        return event;
    }

    /**
     * Create user login event
     */
    public static UserEventDTO userLogin(User user, String sessionId, String ipAddress, String userAgent) {
        UserEventDTO event = new UserEventDTO("USER_LOGIN", user);
        event.setAction("LOGIN");
        event.setSessionId(sessionId);
        event.setIpAddress(ipAddress);
        event.setUserAgent(userAgent);
        return event;
    }

    /**
     * Create user logout event
     */
    public static UserEventDTO userLogout(User user, String sessionId, String reason) {
        UserEventDTO event = new UserEventDTO("USER_LOGOUT", user);
        event.setAction("LOGOUT");
        event.setSessionId(sessionId);
        event.setReason(reason);
        return event;
    }

    /**
     * Create password changed event
     */
    public static UserEventDTO passwordChanged(User user) {
        UserEventDTO event = new UserEventDTO("PASSWORD_CHANGED", user);
        event.setAction("PASSWORD_CHANGE");
        return event;
    }

    /**
     * Create role changed event
     */
    public static UserEventDTO roleChanged(User user, UserRole oldRole, UserRole newRole) {
        UserEventDTO event = new UserEventDTO("ROLE_CHANGED", user);
        event.setAction("ROLE_CHANGE");
        event.addChange("role", oldRole, newRole);
        return event;
    }

    /**
     * Create session expired event
     */
    public static UserEventDTO sessionExpired(User user, String sessionId) {
        UserEventDTO event = new UserEventDTO("SESSION_EXPIRED", user);
        event.setAction("SESSION_EXPIRE");
        event.setSessionId(sessionId);
        event.setReason("Session timeout");
        return event;
    }

    @Override
    public String toString() {
        return "UserEventDTO{" +
                "eventId='" + getEventId() + '\'' +
                ", eventType='" + getEventType() + '\'' +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", role=" + role +
                ", status='" + status + '\'' +
                ", action='" + action + '\'' +
                ", reason='" + reason + '\'' +
                ", changes=" + changes +
                ", userData=" + userData +
                ", timestamp=" + getTimestamp() +
                '}';
    }
} 