package com.smartparking.service;

import com.smartparking.exception.AuthenticationException;
import com.smartparking.exception.InvalidInputException;
import com.smartparking.model.User;
import java.util.List;

/**
 * Phase 2: Structured Programming and Reliability
 * Interface defining contract for user authentication, registration,
 * and user data operations.
 */
public interface UserService {

    /**
     * Registers a new user after full validation.
     * @param user The user object to register.
     * @return true if registration succeeded.
     * @throws InvalidInputException if any input format is invalid or username already exists.
     */
    boolean register(User user) throws InvalidInputException;

    /**
     * Authenticates credentials and returns the logged in User object.
     * @param username The username.
     * @param password The raw password.
     * @return User object on success.
     * @throws AuthenticationException if username not found or password incorrect.
     */
    User authenticate(String username, String password) throws AuthenticationException;

    /**
     * Finds a user by username.
     * @param username The username to look up.
     * @return User object or null if not found.
     */
    User findByUsername(String username);

    /**
     * Checks if a username is already taken.
     */
    boolean isUsernameTaken(String username);

    /**
     * Returns all registered users.
     */
    List<User> getAllUsers();

    /**
     * Updates an existing user's vehicle information.
     */
    boolean updateVehicleInfo(String username, String vehicleNumber, String vehicleType) throws InvalidInputException;
}
