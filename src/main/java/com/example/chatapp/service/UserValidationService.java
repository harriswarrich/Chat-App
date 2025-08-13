package com.example.chatapp.service;

import com.example.chatapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserValidationService {

    private final UserRepository userRepository;

    // Email validation pattern (more strict than basic regex)
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    // Username validation pattern (alphanumeric, underscore, hyphen)
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_-]+$"
    );

    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;

        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors;
        }

        public boolean isValid() { return valid; }
        public List<String> getErrors() { return errors; }
        public String getFirstError() { return errors.isEmpty() ? null : errors.get(0); }
    }

    public ValidationResult validateNewUser(String username, String email, String password) {
        List<String> errors = new ArrayList<>();

        // Validate username
        if (username == null || username.trim().isEmpty()) {
            errors.add("Username is required");
        } else {
            String trimmedUsername = username.trim();
            
            if (trimmedUsername.length() < 3) {
                errors.add("Username must be at least 3 characters long");
            } else if (trimmedUsername.length() > 50) {
                errors.add("Username must be no more than 50 characters long");
            } else if (!USERNAME_PATTERN.matcher(trimmedUsername).matches()) {
                errors.add("Username can only contain letters, numbers, underscores, and hyphens");
            } else {
                try {
                    if (userRepository.existsByUsernameIgnoreCase(trimmedUsername)) {
                        errors.add("Username is already taken");
                    }
                } catch (Exception e) {
                    log.error("Error checking username availability for '{}': {}", trimmedUsername, e.getMessage(), e);
                    errors.add("Unable to verify username availability. Please try again.");
                }
            }
        }

        // Validate email
        if (email == null || email.trim().isEmpty()) {
            errors.add("Email is required");
        } else {
            String normalizedEmail = normalizeEmail(email);
            
            if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
                errors.add("Please enter a valid email address");
            } else {
                try {
                    if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                        errors.add("Email is already registered");
                    }
                } catch (Exception e) {
                    log.error("Error checking email availability for '{}': {}", normalizedEmail, e.getMessage(), e);
                    errors.add("Unable to verify email availability. Please try again.");
                }
            }
        }

        // Validate password
        if (password == null || password.isEmpty()) {
            errors.add("Password is required");
        } else if (password.length() < 6) {
            errors.add("Password must be at least 6 characters long");
        } else if (password.length() > 128) {
            errors.add("Password must be no more than 128 characters long");
        } else if (isWeakPassword(password)) {
            errors.add("Password is too weak. Please include letters and numbers");
        }

        boolean isValid = errors.isEmpty();
        return new ValidationResult(isValid, errors);
    }

    public ValidationResult validateLoginCredentials(String username, String password) {
        List<String> errors = new ArrayList<>();

        if (username == null || username.trim().isEmpty()) {
            errors.add("Username is required");
        }

        if (password == null || password.isEmpty()) {
            errors.add("Password is required");
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }

    public String normalizeEmail(String email) {
        if (email == null) return null;
        return email.toLowerCase().trim();
    }

    public String normalizeUsername(String username) {
        if (username == null) return null;
        return username.trim();
    }

    private boolean isWeakPassword(String password) {
        // Check if password contains at least one letter and one number
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasNumber = password.matches(".*[0-9].*");
        
        return !(hasLetter && hasNumber);
    }

    public boolean isUsernameTaken(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        try {
            return userRepository.existsByUsernameIgnoreCase(username.trim());
        } catch (Exception e) {
            log.error("Error checking username availability for '{}': {}", username.trim(), e.getMessage(), e);
            // Return true to be safe - prevent registration if we can't verify
            return true;
        }
    }

    public boolean isEmailTaken(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        try {
            return userRepository.existsByEmailIgnoreCase(normalizeEmail(email));
        } catch (Exception e) {
            log.error("Error checking email availability for '{}': {}", normalizeEmail(email), e.getMessage(), e);
            // Return true to be safe - prevent registration if we can't verify
            return true;
        }
    }
}
