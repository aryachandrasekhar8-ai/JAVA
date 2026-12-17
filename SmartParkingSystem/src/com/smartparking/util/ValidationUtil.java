package com.smartparking.util;

import com.smartparking.exception.InvalidInputException;
import com.smartparking.model.User;
import java.util.regex.Pattern;

/**
 * Phase 1 & 2: Core Validation Logic in Java (String handling and rules).
 * Validates user fields and inputs before registration and login.
 */
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = 
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    private static final Pattern PHONE_PATTERN = 
            Pattern.compile("^\\+?[0-9]{10,13}$");

    private static final Pattern VEHICLE_PLATE_PATTERN = 
            Pattern.compile("^[A-Z0-9-]{4,16}$", Pattern.CASE_INSENSITIVE);

    /**
     * Checks if a string is null or empty after trimming (Java string handling).
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Validates a username string.
     */
    public static void validateUsername(String username) throws InvalidInputException {
        if (isNullOrEmpty(username)) {
            throw new InvalidInputException("username", "Username cannot be empty or null.");
        }
        String clean = username.trim();
        if (clean.length() < 3 || clean.length() > 20) {
            throw new InvalidInputException("username", "Username must be between 3 and 20 characters.");
        }
        if (!clean.matches("^[a-zA-Z0-9_]+$")) {
            throw new InvalidInputException("username", "Username can only contain alphanumeric characters and underscores.");
        }
    }

    /**
     * Validates a password string.
     */
    public static void validatePassword(String password) throws InvalidInputException {
        if (isNullOrEmpty(password)) {
            throw new InvalidInputException("password", "Password cannot be empty.");
        }
        if (password.length() < 6) {
            throw new InvalidInputException("password", "Password must be at least 6 characters long.");
        }
    }

    /**
     * Validates an email address.
     */
    public static void validateEmail(String email) throws InvalidInputException {
        if (isNullOrEmpty(email)) {
            throw new InvalidInputException("email", "Email address cannot be empty.");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidInputException("email", "Please provide a valid email address (e.g. user@example.com).");
        }
    }

    /**
     * Validates a phone number.
     */
    public static void validatePhone(String phone) throws InvalidInputException {
        if (isNullOrEmpty(phone)) {
            throw new InvalidInputException("phone", "Phone number is required.");
        }
        String digitsOnly = phone.replaceAll("[\\s-]", "");
        if (!PHONE_PATTERN.matcher(digitsOnly).matches()) {
            throw new InvalidInputException("phone", "Phone number must contain 10 to 13 digits, with an optional leading +.");
        }
    }

    /**
     * Validates a vehicle license plate number.
     */
    public static void validateVehicleNumber(String vehicleNumber) throws InvalidInputException {
        if (isNullOrEmpty(vehicleNumber)) {
            throw new InvalidInputException("vehicleNumber", "Vehicle registration plate number is required.");
        }
        String cleaned = vehicleNumber.replaceAll("\\s+", "-").toUpperCase();
        if (!VEHICLE_PLATE_PATTERN.matcher(cleaned).matches()) {
            throw new InvalidInputException("vehicleNumber", "Invalid vehicle plate format (4 to 16 letters, digits, or hyphens).");
        }
    }

    /**
     * Comprehensive validation of User entity during registration.
     */
    public static void validateUserRegistration(User user) throws InvalidInputException {
        if (user == null) {
            throw new InvalidInputException("User entity cannot be null.");
        }
        validateUsername(user.getUsername());
        validatePassword(user.getPassword());
        validateEmail(user.getEmail());
        validatePhone(user.getPhoneNumber());
        validateVehicleNumber(user.getVehicleNumber());
        if (isNullOrEmpty(user.getFullName())) {
            throw new InvalidInputException("fullName", "Full name cannot be empty.");
        }
    }
}
