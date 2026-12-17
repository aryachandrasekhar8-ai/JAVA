package com.smartparking.model;

import java.io.Serializable;

/**
 * Phase 1 / Domain Model: ParkingSpot entity
 * Represents an individual parking slot in the Smart Parking Management System.
 */
public class ParkingSpot implements Serializable {
    private static final long serialVersionUID = 1L;

    private String spotId;           // e.g. "A-101", "B-201", "EV-01"
    private int floor;               // 1, 2, 3
    private String zone;             // "Zone A", "Zone B", "Zone C", "Zone D"
    private String spotType;         // "COMPACT", "SEDAN", "SUV", "EV", "BIKE", "VIP"
    private boolean occupied;
    private double hourlyRate;       // Rate in currency units
    private String currentVehicle;   // Vehicle number parked, or null
    private String bookedBy;         // Username of the driver
    private boolean hasEvCharger;
    private String occupiedSince;    // e.g. "14:30" or null

    public ParkingSpot() {
    }

    public ParkingSpot(String spotId, int floor, String zone, String spotType, double hourlyRate, boolean hasEvCharger) {
        this.spotId = spotId;
        this.floor = floor;
        this.zone = zone;
        this.spotType = spotType;
        this.hourlyRate = hourlyRate;
        this.hasEvCharger = hasEvCharger;
        this.occupied = false;
        this.currentVehicle = null;
        this.bookedBy = null;
        this.occupiedSince = null;
    }

    public ParkingSpot(String spotId, int floor, String zone, String spotType, double hourlyRate, 
                       boolean hasEvCharger, boolean occupied, String currentVehicle, String bookedBy, String occupiedSince) {
        this.spotId = spotId;
        this.floor = floor;
        this.zone = zone;
        this.spotType = spotType;
        this.hourlyRate = hourlyRate;
        this.hasEvCharger = hasEvCharger;
        this.occupied = occupied;
        this.currentVehicle = currentVehicle;
        this.bookedBy = bookedBy;
        this.occupiedSince = occupiedSince;
    }

    // Business Logic Methods
    public void occupy(String vehicleNumber, String username, String timeString) {
        this.occupied = true;
        this.currentVehicle = vehicleNumber;
        this.bookedBy = username;
        this.occupiedSince = timeString;
    }

    public void vacate() {
        this.occupied = false;
        this.currentVehicle = null;
        this.bookedBy = null;
        this.occupiedSince = null;
    }

    // Getters and Setters
    public String getSpotId() {
        return spotId;
    }

    public void setSpotId(String spotId) {
        this.spotId = spotId;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getSpotType() {
        return spotType;
    }

    public void setSpotType(String spotType) {
        this.spotType = spotType;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public String getCurrentVehicle() {
        return currentVehicle;
    }

    public void setCurrentVehicle(String currentVehicle) {
        this.currentVehicle = currentVehicle;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public void setBookedBy(String bookedBy) {
        this.bookedBy = bookedBy;
    }

    public boolean isHasEvCharger() {
        return hasEvCharger;
    }

    public void setHasEvCharger(boolean hasEvCharger) {
        this.hasEvCharger = hasEvCharger;
    }

    public String getOccupiedSince() {
        return occupiedSince;
    }

    public void setOccupiedSince(String occupiedSince) {
        this.occupiedSince = occupiedSince;
    }

    @Override
    public String toString() {
        return "ParkingSpot{" +
                "spotId='" + spotId + '\'' +
                ", floor=" + floor +
                ", zone='" + zone + '\'' +
                ", spotType='" + spotType + '\'' +
                ", occupied=" + occupied +
                ", hourlyRate=" + hourlyRate +
                ", currentVehicle='" + currentVehicle + '\'' +
                '}';
    }
}
