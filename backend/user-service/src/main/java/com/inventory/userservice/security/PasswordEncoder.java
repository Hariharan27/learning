package com.inventory.userservice.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.HashMap;

/**
 * Password Encoder for password validation, strength checking, and encryption.
 * Provides comprehensive password management functionality including validation,
 * strength checking, and history management.
 */
@Component
public class PasswordEncoder {

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    // Password strength requirements
    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 128;
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("\\d");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]");
    private static final Pattern COMMON_PASSWORDS_PATTERN = Pattern.compile(
        "^(password|123456|qwerty|admin|user|test|guest|welcome|login|secret)$", 
        Pattern.CASE_INSENSITIVE
    );

    /**
     * Encode password using BCrypt
     */
    public String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        validatePasswordStrength(rawPassword);
        return bCryptPasswordEncoder.encode(rawPassword);
    }

    /**
     * Check if raw password matches encoded password
     */
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return bCryptPasswordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * Validate password strength
     */
    public boolean isValidPassword(String password) {
        try {
            validatePasswordStrength(password);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate password strength with detailed requirements
     */
    public void validatePasswordStrength(String password) {
        List<String> errors = new ArrayList<>();

        // Check length
        if (password.length() < MIN_LENGTH) {
            errors.add("Password must be at least " + MIN_LENGTH + " characters long");
        }
        if (password.length() > MAX_LENGTH) {
            errors.add("Password must not exceed " + MAX_LENGTH + " characters");
        }

        // Check for uppercase letters
        if (!UPPERCASE_PATTERN.matcher(password).find()) {
            errors.add("Password must contain at least one uppercase letter");
        }

        // Check for lowercase letters
        if (!LOWERCASE_PATTERN.matcher(password).find()) {
            errors.add("Password must contain at least one lowercase letter");
        }

        // Check for digits
        if (!DIGIT_PATTERN.matcher(password).find()) {
            errors.add("Password must contain at least one digit");
        }

        // Check for special characters
        if (!SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            errors.add("Password must contain at least one special character");
        }

        // Check for common passwords
        if (COMMON_PASSWORDS_PATTERN.matcher(password).matches()) {
            errors.add("Password cannot be a common password");
        }

        // Check for consecutive characters
        if (hasConsecutiveCharacters(password)) {
            errors.add("Password cannot contain consecutive characters (e.g., 123, abc)");
        }

        // Check for repeated characters
        if (hasRepeatedCharacters(password)) {
            errors.add("Password cannot contain repeated characters (e.g., aaa, 111)");
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Password validation failed: " + String.join(", ", errors));
        }
    }

    /**
     * Get password strength score (0-100)
     */
    public int getPasswordStrengthScore(String password) {
        int score = 0;

        // Length score (0-25 points)
        if (password.length() >= MIN_LENGTH) {
            score += Math.min(25, (password.length() - MIN_LENGTH) * 2);
        }

        // Character variety score (0-25 points)
        int varietyScore = 0;
        if (UPPERCASE_PATTERN.matcher(password).find()) varietyScore += 5;
        if (LOWERCASE_PATTERN.matcher(password).find()) varietyScore += 5;
        if (DIGIT_PATTERN.matcher(password).find()) varietyScore += 5;
        if (SPECIAL_CHAR_PATTERN.matcher(password).find()) varietyScore += 5;
        if (password.length() > 12) varietyScore += 5;
        score += varietyScore;

        // Complexity score (0-25 points)
        int complexityScore = 0;
        if (!hasConsecutiveCharacters(password)) complexityScore += 10;
        if (!hasRepeatedCharacters(password)) complexityScore += 10;
        if (!COMMON_PASSWORDS_PATTERN.matcher(password).matches()) complexityScore += 5;
        score += complexityScore;

        // Entropy score (0-25 points)
        int uniqueChars = (int) password.chars().distinct().count();
        score += Math.min(25, uniqueChars * 2);

        return Math.min(100, score);
    }

    /**
     * Get password strength level
     */
    public String getPasswordStrengthLevel(String password) {
        int score = getPasswordStrengthScore(password);
        
        if (score >= 80) return "VERY_STRONG";
        if (score >= 60) return "STRONG";
        if (score >= 40) return "MEDIUM";
        if (score >= 20) return "WEAK";
        return "VERY_WEAK";
    }

    /**
     * Check if password has consecutive characters
     */
    private boolean hasConsecutiveCharacters(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            char c1 = password.charAt(i);
            char c2 = password.charAt(i + 1);
            char c3 = password.charAt(i + 2);
            
            if (Character.isDigit(c1) && Character.isDigit(c2) && Character.isDigit(c3)) {
                if (c2 == c1 + 1 && c3 == c2 + 1) return true;
                if (c2 == c1 - 1 && c3 == c2 - 1) return true;
            }
            
            if (Character.isLetter(c1) && Character.isLetter(c2) && Character.isLetter(c3)) {
                if (c2 == c1 + 1 && c3 == c2 + 1) return true;
                if (c2 == c1 - 1 && c3 == c2 - 1) return true;
            }
        }
        return false;
    }

    /**
     * Check if password has repeated characters
     */
    private boolean hasRepeatedCharacters(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            char c1 = password.charAt(i);
            char c2 = password.charAt(i + 1);
            char c3 = password.charAt(i + 2);
            
            if (c1 == c2 && c2 == c3) return true;
        }
        return false;
    }

    /**
     * Generate a secure random password
     */
    public String generateSecurePassword() {
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        
        StringBuilder password = new StringBuilder();
        
        // Ensure at least one character from each category
        password.append(uppercase.charAt((int) (Math.random() * uppercase.length())));
        password.append(lowercase.charAt((int) (Math.random() * lowercase.length())));
        password.append(digits.charAt((int) (Math.random() * digits.length())));
        password.append(special.charAt((int) (Math.random() * special.length())));
        
        // Fill the rest with random characters
        String allChars = uppercase + lowercase + digits + special;
        for (int i = 4; i < MIN_LENGTH; i++) {
            password.append(allChars.charAt((int) (Math.random() * allChars.length())));
        }
        
        // Shuffle the password
        return shuffleString(password.toString());
    }

    /**
     * Shuffle a string randomly
     */
    private String shuffleString(String input) {
        char[] characters = input.toCharArray();
        for (int i = characters.length - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            char temp = characters[i];
            characters[i] = characters[j];
            characters[j] = temp;
        }
        return new String(characters);
    }

    /**
     * Check if password meets minimum requirements
     */
    public boolean meetsMinimumRequirements(String password) {
        return password != null &&
               password.length() >= MIN_LENGTH &&
               UPPERCASE_PATTERN.matcher(password).find() &&
               LOWERCASE_PATTERN.matcher(password).find() &&
               DIGIT_PATTERN.matcher(password).find() &&
               SPECIAL_CHAR_PATTERN.matcher(password).find() &&
               !COMMON_PASSWORDS_PATTERN.matcher(password).matches();
    }

    /**
     * Get password requirements description
     */
    public String getPasswordRequirements() {
        return String.format(
            "Password must meet the following requirements:\n" +
            "- At least %d characters long\n" +
            "- At least one uppercase letter\n" +
            "- At least one lowercase letter\n" +
            "- At least one digit\n" +
            "- At least one special character\n" +
            "- Cannot be a common password\n" +
            "- Cannot contain consecutive characters\n" +
            "- Cannot contain repeated characters",
            MIN_LENGTH
        );
    }

    /**
     * Get password statistics
     */
    public Map<String, Object> getPasswordStatistics(String password) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("length", password.length());
        stats.put("strengthScore", getPasswordStrengthScore(password));
        stats.put("strengthLevel", getPasswordStrengthLevel(password));
        stats.put("hasUppercase", UPPERCASE_PATTERN.matcher(password).find());
        stats.put("hasLowercase", LOWERCASE_PATTERN.matcher(password).find());
        stats.put("hasDigits", DIGIT_PATTERN.matcher(password).find());
        stats.put("hasSpecialChars", SPECIAL_CHAR_PATTERN.matcher(password).find());
        stats.put("isCommonPassword", COMMON_PASSWORDS_PATTERN.matcher(password).matches());
        stats.put("hasConsecutiveChars", hasConsecutiveCharacters(password));
        stats.put("hasRepeatedChars", hasRepeatedCharacters(password));
        stats.put("meetsMinimumRequirements", meetsMinimumRequirements(password));
        return stats;
    }
} 