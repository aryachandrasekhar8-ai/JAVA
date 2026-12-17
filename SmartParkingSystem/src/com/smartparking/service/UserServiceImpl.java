package com.smartparking.service;

import com.smartparking.exception.AuthenticationException;
import com.smartparking.exception.InvalidInputException;
import com.smartparking.model.User;
import com.smartparking.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Phase 2: Structured Programming and Reliability
 * Implementation of UserService with thread-safe persistence and pre-seeded sample data.
 */
public class UserServiceImpl implements UserService {

    private static UserServiceImpl instance;
    private final Map<String, User> userDatabase = new ConcurrentHashMap<>();

    // Singleton pattern for application-wide service access
    public static synchronized UserServiceImpl getInstance() {
        if (instance == null) {
            instance = new UserServiceImpl();
        }
        return instance;
    }

    public UserServiceImpl() {
        seedSampleUsers();
    }

    private void seedSampleUsers() {
        // Pre-seeded users for demo & testing
        User admin = new User(
                "admin", "admin123", "John Administrator",
                "admin@smartparking.io", "+919876543210", "DL-01-ADM-01",
                "SUV", "ADMIN"
        );

        User driver1 = new User(
                "sarah", "sarah123", "Sarah Jenkins",
                "sarah.j@example.com", "+919812345678", "KA-05-MJ-9921",
                "Sedan", "DRIVER"
        );

        User driver2 = new User(
                "alex_ev", "alex123", "Alex Chen",
                "alex.chen@evmail.com", "+919700112233", "MH-12-EV-4400",
                "EV", "DRIVER"
        );

        userDatabase.put(admin.getUsername().toLowerCase(), admin);
        userDatabase.put(driver1.getUsername().toLowerCase(), driver1);
        userDatabase.put(driver2.getUsername().toLowerCase(), driver2);
    }

    @Override
    public synchronized boolean register(User user) throws InvalidInputException {
        if (user == null) {
            throw new InvalidInputException("User entity cannot be null.");
        }
        user.setUsername(user.getUsername() == null ? null : user.getUsername().trim());
        user.setFullName(user.getFullName() == null ? null : user.getFullName().trim());
        user.setEmail(user.getEmail() == null ? null : user.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        user.setPhoneNumber(user.getPhoneNumber() == null ? null : user.getPhoneNumber().trim());
        user.setVehicleNumber(user.getVehicleNumber() == null ? null : user.getVehicleNumber().trim().replaceAll("\\s+", "-").toUpperCase(java.util.Locale.ROOT));
        user.setVehicleType(user.getVehicleType() == null ? null : user.getVehicleType().trim());
        // 1. Validate all fields (Phase 1 & 2 validation logic)
        ValidationUtil.validateUserRegistration(user);

        String usernameKey = user.getUsername().toLowerCase().trim();

        // 2. Check for duplicate username
        if (userDatabase.containsKey(usernameKey)) {
            throw new InvalidInputException("username", "The username '" + user.getUsername() + "' is already registered.");
        }

        // 3. Check for duplicate email
        for (User existing : userDatabase.values()) {
            if (existing.getEmail().equalsIgnoreCase(user.getEmail())) {
                throw new InvalidInputException("email", "The email address '" + user.getEmail() + "' is already in use.");
            }
        }

        // 4. Save user
        userDatabase.put(usernameKey, user);
        return true;
    }

    @Override
    public User authenticate(String username, String password) throws AuthenticationException {
        // Basic check
        if (ValidationUtil.isNullOrEmpty(username) || ValidationUtil.isNullOrEmpty(password)) {
            throw new AuthenticationException("Both username and password are required.");
        }

        String usernameKey = username.toLowerCase().trim();
        User user = userDatabase.get(usernameKey);

        if (user == null) {
            throw new AuthenticationException("Invalid username or password.");
        }

        if (!user.getPassword().equals(password)) {
            throw new AuthenticationException("Invalid username or password.");
        }

        return user;
    }

    @Override
    public User findByUsername(String username) {
        if (username == null) return null;
        return userDatabase.get(username.toLowerCase().trim());
    }

    @Override
    public boolean isUsernameTaken(String username) {
        if (username == null) return false;
        return userDatabase.containsKey(username.toLowerCase().trim());
    }

    @Override
    public List<User> getAllUsers() {
        return new ArrayList<>(userDatabase.values());
    }

    @Override
    public boolean updateVehicleInfo(String username, String vehicleNumber, String vehicleType) throws InvalidInputException {
        User user = findByUsername(username);
        if (user == null) {
            throw new InvalidInputException("User not found.");
        }
        ValidationUtil.validateVehicleNumber(vehicleNumber);
        user.setVehicleNumber(vehicleNumber.trim().toUpperCase());
        if (vehicleType != null && !vehicleType.trim().isEmpty()) {
            user.setVehicleType(vehicleType.trim());
        }
        return true;
    }
}
