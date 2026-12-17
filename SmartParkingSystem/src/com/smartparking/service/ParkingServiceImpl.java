package com.smartparking.service;

import com.smartparking.exception.SlotUnavailableException;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Implementation of ParkingService with rich mock datasets,
 * thread-safe slot allocations, and realistic seed data.
 */
public class ParkingServiceImpl implements ParkingService {

    private static ParkingServiceImpl instance;

    private final Map<String, ParkingSpot> spotMap = new ConcurrentHashMap<>();
    private final Map<String, ParkingTicket> ticketMap = new ConcurrentHashMap<>();
    private final AtomicInteger ticketCounter = new AtomicInteger(1001);

    public static synchronized ParkingServiceImpl getInstance() {
        if (instance == null) {
            instance = new ParkingServiceImpl();
        }
        return instance;
    }

    public ParkingServiceImpl() {
        seedParkingData();
    }

    private void seedParkingData() {
        // Floor 1: Zone A (Standard) & Zone B (SUV)
        addSpot(new ParkingSpot("A-101", 1, "Zone A", "SEDAN", 50.0, false));
        addSpot(new ParkingSpot("A-102", 1, "Zone A", "SEDAN", 50.0, false));
        addSpot(new ParkingSpot("A-103", 1, "Zone A", "COMPACT", 40.0, false));
        addSpot(new ParkingSpot("A-104", 1, "Zone A", "COMPACT", 40.0, false));
        addSpot(new ParkingSpot("A-105", 1, "Zone A", "SEDAN", 50.0, false));
        addSpot(new ParkingSpot("A-106", 1, "Zone A", "SEDAN", 50.0, false));

        addSpot(new ParkingSpot("B-101", 1, "Zone B", "SUV", 65.0, false));
        addSpot(new ParkingSpot("B-102", 1, "Zone B", "SUV", 65.0, false));
        addSpot(new ParkingSpot("B-103", 1, "Zone B", "SUV", 65.0, false));
        addSpot(new ParkingSpot("B-104", 1, "Zone B", "SUV", 65.0, false));

        // Floor 2: Zone C (EV Fast Charging) & Zone D (Bikes)
        addSpot(new ParkingSpot("EV-201", 2, "Zone C", "EV", 75.0, true));
        addSpot(new ParkingSpot("EV-202", 2, "Zone C", "EV", 75.0, true));
        addSpot(new ParkingSpot("EV-203", 2, "Zone C", "EV", 75.0, true));
        addSpot(new ParkingSpot("EV-204", 2, "Zone C", "EV", 75.0, true));

        addSpot(new ParkingSpot("BK-201", 2, "Zone D", "BIKE", 20.0, false));
        addSpot(new ParkingSpot("BK-202", 2, "Zone D", "BIKE", 20.0, false));
        addSpot(new ParkingSpot("BK-203", 2, "Zone D", "BIKE", 20.0, false));
        addSpot(new ParkingSpot("BK-204", 2, "Zone D", "BIKE", 20.0, false));

        // Floor 3: VIP / Valet
        addSpot(new ParkingSpot("VIP-301", 3, "Zone VIP", "VIP", 120.0, true));
        addSpot(new ParkingSpot("VIP-302", 3, "Zone VIP", "VIP", 120.0, true));
        addSpot(new ParkingSpot("VIP-303", 3, "Zone VIP", "VIP", 120.0, false));

        // Pre-occupy a few spots for realistic demo
        ParkingSpot spot1 = spotMap.get("A-102");
        if (spot1 != null) {
            spot1.occupy("KA-05-MJ-9921", "sarah", "13:30");
            ParkingTicket t1 = new ParkingTicket("TKT-1000", "sarah", "A-102", "KA-05-MJ-9921", "Sedan", 50.0, LocalDateTime.now().minusHours(2));
            ticketMap.put(t1.getTicketId(), t1);
        }

        ParkingSpot spot2 = spotMap.get("EV-201");
        if (spot2 != null) {
            spot2.occupy("MH-12-EV-4400", "alex_ev", "14:15");
            ParkingTicket t2 = new ParkingTicket("TKT-1001", "alex_ev", "EV-201", "MH-12-EV-4400", "EV", 75.0, LocalDateTime.now().minusMinutes(75));
            ticketMap.put(t2.getTicketId(), t2);
        }

        ParkingSpot spot3 = spotMap.get("B-101");
        if (spot3 != null) {
            spot3.occupy("DL-01-ADM-01", "admin", "11:00");
            ParkingTicket t3 = new ParkingTicket("TKT-0998", "admin", "B-101", "DL-01-ADM-01", "SUV", 65.0, LocalDateTime.now().minusHours(3));
            ticketMap.put(t3.getTicketId(), t3);
        }
    }

    private void addSpot(ParkingSpot spot) {
        spotMap.put(spot.getSpotId(), spot);
    }

    @Override
    public List<ParkingSpot> getAllSpots() {
        return new ArrayList<>(spotMap.values()).stream()
                .sorted(Comparator.comparing(ParkingSpot::getSpotId))
                .collect(Collectors.toList());
    }

    @Override
    public List<ParkingSpot> getSpotsByFloor(int floor) {
        return spotMap.values().stream()
                .filter(s -> s.getFloor() == floor)
                .sorted(Comparator.comparing(ParkingSpot::getSpotId))
                .collect(Collectors.toList());
    }

    @Override
    public List<ParkingSpot> getSpotsByZone(String zone) {
        return spotMap.values().stream()
                .filter(s -> s.getZone().equalsIgnoreCase(zone))
                .sorted(Comparator.comparing(ParkingSpot::getSpotId))
                .collect(Collectors.toList());
    }

    @Override
    public List<ParkingSpot> getAvailableSpots() {
        return spotMap.values().stream()
                .filter(s -> !s.isOccupied())
                .sorted(Comparator.comparing(ParkingSpot::getSpotId))
                .collect(Collectors.toList());
    }

    @Override
    public ParkingSpot getSpotById(String spotId) {
        if (spotId == null) return null;
        return spotMap.get(spotId.toUpperCase().trim());
    }

    @Override
    public synchronized ParkingTicket bookSpot(String spotId, String username, String vehicleNumber, String vehicleType) 
            throws SlotUnavailableException {
        if (getActiveTicketForUser(username) != null) {
            throw new SlotUnavailableException("You already have an active parking session. Check out before booking another spot.");
        }
        ParkingSpot spot = getSpotById(spotId);
        if (spot == null) {
            throw new SlotUnavailableException("Parking spot '" + spotId + "' does not exist.");
        }
        if (spot.isOccupied()) {
            throw new SlotUnavailableException("Parking spot '" + spotId + "' is currently occupied by vehicle " + spot.getCurrentVehicle());
        }

        // Occupy spot
        String timeStr = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        spot.occupy(vehicleNumber, username, timeStr);

        // Generate Ticket
        String ticketId = "TKT-" + ticketCounter.incrementAndGet();
        ParkingTicket ticket = new ParkingTicket(
                ticketId,
                username,
                spot.getSpotId(),
                vehicleNumber,
                vehicleType != null ? vehicleType : spot.getSpotType(),
                spot.getHourlyRate(),
                LocalDateTime.now()
        );

        ticketMap.put(ticketId, ticket);
        return ticket;
    }

    @Override
    public synchronized ParkingTicket checkoutTicket(String ticketId) {
        ParkingTicket ticket = ticketMap.get(ticketId);
        if (ticket == null || !"ACTIVE".equals(ticket.getStatus())) {
            return ticket;
        }

        // Checkout ticket
        ticket.checkout(LocalDateTime.now());

        // Vacate spot
        ParkingSpot spot = spotMap.get(ticket.getSpotId());
        if (spot != null) {
            spot.vacate();
        }

        return ticket;
    }

    @Override
    public List<ParkingTicket> getTicketsByUsername(String username) {
        if (username == null) return Collections.emptyList();
        return ticketMap.values().stream()
                .filter(t -> t.getUsername().equalsIgnoreCase(username))
                .sorted(Comparator.comparing(ParkingTicket::getEntryTime).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public ParkingTicket getActiveTicketForUser(String username) {
        if (username == null) return null;
        return ticketMap.values().stream()
                .filter(t -> t.getUsername().equalsIgnoreCase(username) && "ACTIVE".equals(t.getStatus()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Map<String, Object> getDashboardStatistics() {
        int total = spotMap.size();
        long occupied = spotMap.values().stream().filter(ParkingSpot::isOccupied).count();
        long available = total - occupied;
        long evTotal = spotMap.values().stream().filter(ParkingSpot::isHasEvCharger).count();
        long evAvailable = spotMap.values().stream().filter(s -> s.isHasEvCharger() && !s.isOccupied()).count();
        
        double totalRevenue = ticketMap.values().stream()
                .mapToDouble(ParkingTicket::getTotalAmount)
                .sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSpots", total);
        stats.put("occupiedSpots", occupied);
        stats.put("availableSpots", available);
        stats.put("occupancyRate", total > 0 ? Math.round(((double) occupied / total) * 100) : 0);
        stats.put("evTotal", evTotal);
        stats.put("evAvailable", evAvailable);
        stats.put("totalRevenue", totalRevenue);
        stats.put("activeTicketsCount", ticketMap.values().stream().filter(t -> "ACTIVE".equals(t.getStatus())).count());

        return stats;
    }
}
