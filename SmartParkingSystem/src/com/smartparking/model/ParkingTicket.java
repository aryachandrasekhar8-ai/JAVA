package com.smartparking.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Duration;

/**
 * Phase 1 / Domain Model: ParkingTicket entity
 * Represents an active or completed parking ticket with entry time, exit time, and fee calculations.
 */
public class ParkingTicket implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ticketId;
    private String username;
    private String spotId;
    private String vehicleNumber;
    private String vehicleType;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double hourlyRate;
    private double totalAmount;
    private String status;        // "ACTIVE", "COMPLETED", "CANCELLED"
    private String paymentStatus; // "PAID", "PENDING"

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ParkingTicket() {
    }

    public ParkingTicket(String ticketId, String username, String spotId, String vehicleNumber, 
                         String vehicleType, double hourlyRate, LocalDateTime entryTime) {
        this.ticketId = ticketId;
        this.username = username;
        this.spotId = spotId;
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        this.hourlyRate = hourlyRate;
        this.entryTime = entryTime != null ? entryTime : LocalDateTime.now();
        this.status = "ACTIVE";
        this.paymentStatus = "PENDING";
        this.totalAmount = hourlyRate; // Minimum 1 hour charge
    }

    // Method to calculate and finalize parking fee on exit
    public double calculateFee(LocalDateTime currentTime) {
        if (currentTime == null) {
            currentTime = LocalDateTime.now();
        }
        Duration duration = Duration.between(entryTime, currentTime);
        long minutes = Math.max(1, duration.toMinutes());
        long hours = (long) Math.ceil((double) minutes / 60.0);
        if (hours < 1) hours = 1;
        this.totalAmount = hours * hourlyRate;
        return this.totalAmount;
    }

    public void checkout(LocalDateTime exitTime) {
        this.exitTime = exitTime != null ? exitTime : LocalDateTime.now();
        calculateFee(this.exitTime);
        this.status = "COMPLETED";
        this.paymentStatus = "PAID";
    }

    // Formatted getters for JSP display
    public String getFormattedEntryTime() {
        return entryTime != null ? entryTime.format(FORMATTER) : "N/A";
    }

    public String getFormattedExitTime() {
        return exitTime != null ? exitTime.format(FORMATTER) : "Active Now";
    }

    public long getDurationMinutes() {
        LocalDateTime end = (exitTime != null) ? exitTime : LocalDateTime.now();
        return Math.max(1, Duration.between(entryTime, end).toMinutes());
    }

    // Getters and Setters
    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSpotId() {
        return spotId;
    }

    public void setSpotId(String spotId) {
        this.spotId = spotId;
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

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    @Override
    public String toString() {
        return "ParkingTicket{" +
                "ticketId='" + ticketId + '\'' +
                ", username='" + username + '\'' +
                ", spotId='" + spotId + '\'' +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                ", status='" + status + '\'' +
                ", totalAmount=" + totalAmount +
                '}';
    }
}
