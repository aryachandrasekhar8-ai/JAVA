package com.smartparking.service;

import com.smartparking.exception.SlotUnavailableException;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;

import java.util.List;
import java.util.Map;

/**
 * Interface for Parking Operations (booking, releasing, slot queries, statistics).
 */
public interface ParkingService {

    List<ParkingSpot> getAllSpots();

    List<ParkingSpot> getSpotsByFloor(int floor);

    List<ParkingSpot> getSpotsByZone(String zone);

    List<ParkingSpot> getAvailableSpots();

    ParkingSpot getSpotById(String spotId);

    ParkingTicket bookSpot(String spotId, String username, String vehicleNumber, String vehicleType) 
            throws SlotUnavailableException;

    ParkingTicket checkoutTicket(String ticketId);

    List<ParkingTicket> getTicketsByUsername(String username);

    ParkingTicket getActiveTicketForUser(String username);

    Map<String, Object> getDashboardStatistics();
}
