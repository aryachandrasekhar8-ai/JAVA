package com.smartparking.util;

import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.User;
import java.util.List;

/**
 * Phase 3: Web Interface and Client Interaction
 * Utility to represent User and Parking data structures in standard JSON format.
 */
public class JsonUtil {

    /**
     * Escapes special characters for clean JSON output.
     */
    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Converts a User object into a formatted JSON string.
     */
    public static String userToJson(User user) {
        if (user == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"username\": \"").append(escape(user.getUsername())).append("\",\n");
        sb.append("  \"fullName\": \"").append(escape(user.getFullName())).append("\",\n");
        sb.append("  \"email\": \"").append(escape(user.getEmail())).append("\",\n");
        sb.append("  \"phoneNumber\": \"").append(escape(user.getPhoneNumber())).append("\",\n");
        sb.append("  \"vehicleNumber\": \"").append(escape(user.getVehicleNumber())).append("\",\n");
        sb.append("  \"vehicleType\": \"").append(escape(user.getVehicleType())).append("\",\n");
        sb.append("  \"role\": \"").append(escape(user.getRole())).append("\",\n");
        sb.append("  \"registrationDate\": \"").append(escape(user.getRegistrationDate())).append("\"\n");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Converts a ParkingSpot object to a JSON string.
     */
    public static String spotToJson(ParkingSpot spot) {
        if (spot == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"spotId\":\"").append(escape(spot.getSpotId())).append("\",");
        sb.append("\"floor\":").append(spot.getFloor()).append(",");
        sb.append("\"zone\":\"").append(escape(spot.getZone())).append("\",");
        sb.append("\"spotType\":\"").append(escape(spot.getSpotType())).append("\",");
        sb.append("\"occupied\":").append(spot.isOccupied()).append(",");
        sb.append("\"hourlyRate\":").append(spot.getHourlyRate()).append(",");
        sb.append("\"hasEvCharger\":").append(spot.isHasEvCharger()).append(",");
        sb.append("\"currentVehicle\":\"").append(escape(spot.getCurrentVehicle())).append("\",");
        sb.append("\"bookedBy\":\"").append(escape(spot.getBookedBy())).append("\",");
        sb.append("\"occupiedSince\":\"").append(escape(spot.getOccupiedSince())).append("\"");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Converts a list of ParkingSpots to a JSON Array string.
     */
    public static String spotListToJson(List<ParkingSpot> spots) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < spots.size(); i++) {
            sb.append("  ").append(spotToJson(spots.get(i)));
            if (i < spots.size() - 1) {
                sb.append(",\n");
            } else {
                sb.append("\n");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Converts a ParkingTicket object to JSON.
     */
    public static String ticketToJson(ParkingTicket ticket) {
        if (ticket == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"ticketId\":\"").append(escape(ticket.getTicketId())).append("\",");
        sb.append("\"username\":\"").append(escape(ticket.getUsername())).append("\",");
        sb.append("\"spotId\":\"").append(escape(ticket.getSpotId())).append("\",");
        sb.append("\"vehicleNumber\":\"").append(escape(ticket.getVehicleNumber())).append("\",");
        sb.append("\"vehicleType\":\"").append(escape(ticket.getVehicleType())).append("\",");
        sb.append("\"entryTime\":\"").append(escape(ticket.getFormattedEntryTime())).append("\",");
        sb.append("\"exitTime\":\"").append(escape(ticket.getFormattedExitTime())).append("\",");
        sb.append("\"durationMinutes\":").append(ticket.getDurationMinutes()).append(",");
        sb.append("\"hourlyRate\":").append(ticket.getHourlyRate()).append(",");
        sb.append("\"totalAmount\":").append(ticket.getTotalAmount()).append(",");
        sb.append("\"status\":\"").append(escape(ticket.getStatus())).append("\",");
        sb.append("\"paymentStatus\":\"").append(escape(ticket.getPaymentStatus())).append("\"");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Converts a list of ParkingTickets to JSON array.
     */
    public static String ticketListToJson(List<ParkingTicket> tickets) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < tickets.size(); i++) {
            sb.append("  ").append(ticketToJson(tickets.get(i)));
            if (i < tickets.size() - 1) {
                sb.append(",\n");
            } else {
                sb.append("\n");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
