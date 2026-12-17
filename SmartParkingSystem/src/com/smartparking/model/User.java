package com.smartparking.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Phase 1: Core Application Setup and Design
 * Represents the User entity in the Smart Parking Management System.
 * Encapsulates user credentials, personal details, and vehicle information.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    // Attributes
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String vehicleNumber;
    private String vehicleType; // "Sedan", "SUV", "EV", "Hatchback", "Two-Wheeler"
    private String role;        // "DRIVER" or "ADMIN"
    private String registrationDate;

    // Default Constructor
    public User() {
        this.registrationDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.role = "DRIVER";
    }

    // Parameterized Constructor (Basic for Phase 1 identification)
    public User(String username, String password) {
        this();
        this.username = username;
        this.password = password;
    }

    // Full Parameterized Constructor
    public User(String username, String password, String fullName, String email, 
                String phoneNumber, String vehicleNumber, String vehicleType, String role) {
        this();
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        if (role != null && !role.trim().isEmpty()) {
            this.role = role.toUpperCase();
        }
    }

    // Phase 1 Method: Display summary of user details
    public String displayUserInfo() {
        return String.format("User: %s (%s) | Vehicle: %s [%s] | Contact: %s | Role: %s",
                fullName != null ? fullName : username,
                email,
                vehicleNumber != null ? vehicleNumber : "N/A",
                vehicleType != null ? vehicleType : "Standard",
                phoneNumber != null ? phoneNumber : "N/A",
                role);
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }

    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", role='" + role + '\'' +
                ", registrationDate='" + registrationDate + '\'' +
                '}';
    }
}
