<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.smartparking.model.User" %>
<%@ page import="com.smartparking.model.ParkingSpot" %>
<%@ page import="com.smartparking.service.ParkingServiceImpl" %>
<%@ page import="java.util.List" %>
<%
    // Phase 4: Restrict dashboard access without login
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.html?error=" + java.net.URLEncoder.encode("Please log in to view parking slots.", "UTF-8"));
        return;
    }

    ParkingServiceImpl parkingService = ParkingServiceImpl.getInstance();
    List<ParkingSpot> allSpots = parkingService.getAllSpots();

    String errorParam = request.getParameter("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>2D Smart Parking Lot - Live Grid</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

    <!-- Header Navigation -->
    <header class="navbar">
        <div class="container nav-container">
            <a href="dashboard.jsp" class="brand">
                <div class="brand-icon">🗺️</div>
                <span>ParkSmart <small style="font-size: 0.75rem; color: var(--accent-cyan);">2D Lot</small></span>
            </a>
            <ul class="nav-links">
                <li><a href="dashboard.jsp" class="nav-link">Dashboard</a></li>
                <li><a href="parking-slots.jsp" class="nav-link active">Interactive Lot</a></li>
                <li><a href="my-tickets.jsp" class="nav-link">My Tickets</a></li>
                <li>
                    <span style="font-size: 0.85rem; color: var(--text-secondary);">
                        <%= currentUser.getUsername() %>
                    </span>
                </li>
                <li><a href="logout" class="btn btn-secondary btn-sm" style="color: var(--accent-rose); border-color: rgba(244,63,94,0.3);">Sign Out 🚪</a></li>
            </ul>
        </div>
    </header>

    <!-- Main Content -->
    <main class="container" style="padding-top: 36px; padding-bottom: 60px;">

        <% if (errorParam != null) { %>
            <div class="alert alert-error">
                <span>⚠️</span>
                <div><%= errorParam %></div>
            </div>
        <% } %>

        <div class="section-header">
            <div>
                <h1 style="font-size: 1.8rem; font-weight: 700; margin-bottom: 6px;">
                    🅿️ Multi-Level 2D Parking Bay
                </h1>
                <p style="color: var(--text-secondary); font-size: 0.95rem;">
                    Click any vacant (emerald) spot to instantly reserve it for your vehicle.
                </p>
            </div>
            
            <!-- Visual Legend -->
            <div class="parking-legend">
                <div class="legend-item"><span class="legend-dot vacant"></span> Vacant (Available)</div>
                <div class="legend-item"><span class="legend-dot occupied"></span> Occupied</div>
                <div class="legend-item"><span class="legend-dot ev"></span> EV Charging</div>
                <div class="legend-item"><span class="legend-dot vip"></span> VIP / Valet</div>
            </div>
        </div>

        <!-- Filter Tabs -->
        <div class="tabs-nav">
            <button class="tab-btn active" data-filter="all">🌐 All Bays (21 Spots)</button>
            <button class="tab-btn" data-filter="floor-1">🏢 Floor 1 (Standard &amp; SUV)</button>
            <button class="tab-btn" data-filter="floor-2">⚡ Floor 2 (EV &amp; Bikes)</button>
            <button class="tab-btn" data-filter="floor-3">⭐ Floor 3 (VIP Valet)</button>
            <button class="tab-btn" data-filter="available">🟢 Available Only</button>
            <button class="tab-btn" data-filter="ev">🔌 EV Charging Only</button>
        </div>

        <!-- 2D Slot Visual Grid -->
        <div class="slots-grid">
            <% for (ParkingSpot spot : allSpots) { 
                boolean isOccupied = spot.isOccupied();
                String statusClass = isOccupied ? "occupied" : "vacant";
                String badgeText = isOccupied ? "Occupied" : "Vacant";
            %>
                <div class="slot-card <%= statusClass %> <%= spot.isHasEvCharger() ? "is-ev" : "" %>"
                     data-id="<%= spot.getSpotId() %>"
                     data-floor="<%= spot.getFloor() %>"
                     data-zone="<%= spot.getZone() %>"
                     data-rate="<%= spot.getHourlyRate() %>"
                     data-type="<%= spot.getSpotType() %>"
                     data-ev="<%= spot.isHasEvCharger() %>">

                    <div class="slot-header">
                        <span class="slot-id"><%= spot.getSpotId() %></span>
                        <span class="slot-badge <%= statusClass %>"><%= badgeText %></span>
                    </div>

                    <div class="slot-body">
                        <div class="slot-type">
                            <%= spot.isHasEvCharger() ? "⚡ EV Port" : "🚗 " + spot.getSpotType() %>
                        </div>
                        <div style="font-size: 0.75rem; color: var(--text-muted); margin-top: 2px;">
                            <%= spot.getZone() %> • F<%= spot.getFloor() %>
                        </div>
                        <% if (isOccupied) { %>
                            <div class="slot-vehicle">
                                <%= spot.getCurrentVehicle() != null ? spot.getCurrentVehicle() : "PARKED" %>
                            </div>
                        <% } else { %>
                            <div style="font-size: 0.8rem; color: var(--accent-emerald); font-weight: 600; margin-top: 6px;">
                                Ready to Park
                            </div>
                        <% } %>
                    </div>

                    <div class="slot-footer">
                        <span class="slot-rate">₹<%= spot.getHourlyRate() %>/hr</span>
                        <% if (!isOccupied) { %>
                            <span style="color: var(--accent-cyan); font-weight: 600; font-size: 0.78rem;">Book ↗</span>
                        <% } else { %>
                            <span style="color: var(--text-muted); font-size: 0.75rem;">In Use</span>
                        <% } %>
                    </div>

                </div>
            <% } %>
        </div>

        <!-- Phase 3 Live JSON API Link -->
        <div style="margin-top: 36px; padding: 20px; background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-md); display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 14px;">
            <div>
                <strong style="color: var(--accent-cyan);">📡 Live RESTful API Endpoint (Phase 3 &amp; 4 JSON):</strong>
                <p style="color: var(--text-secondary); font-size: 0.85rem; margin-top: 4px;">
                    Access real-time parking telemetry structured in JSON: <code>GET /api/slots</code>
                </p>
            </div>
            <a href="api/slots" target="_blank" class="btn btn-secondary btn-sm">
                View Raw JSON Output ↗
            </a>
        </div>

    </main>

    <!-- Booking Confirmation Modal -->
    <div id="bookingModal" class="modal-overlay">
        <div class="modal-content">
            <button id="closeModal" class="modal-close">&times;</button>
            <div style="text-align: center; margin-bottom: 20px;">
                <div style="font-size: 2.2rem; margin-bottom: 6px;">🅿️</div>
                <h3 style="font-size: 1.4rem; font-weight: 700;">Confirm Spot Reservation</h3>
                <p style="color: var(--text-secondary); font-size: 0.9rem;">
                    Allocate spot <strong id="modal_spotDisplay" style="color: var(--accent-cyan);"></strong>
                </p>
            </div>

            <form action="book-slot" method="POST">
                <input type="hidden" id="modal_spotId" name="spotId" value="">

                <div class="form-group">
                    <label class="form-label">Vehicle License Plate</label>
                    <input type="text" name="vehicleNumber" class="form-control" 
                           value="<%= currentUser.getVehicleNumber() %>" required style="text-transform: uppercase;">
                </div>

                <div class="form-group">
                    <label class="form-label">Vehicle Classification</label>
                    <input type="text" name="vehicleType" class="form-control" 
                           value="<%= currentUser.getVehicleType() %>" readonly style="opacity: 0.85;">
                </div>

                <div style="background: rgba(255,255,255,0.04); padding: 14px; border-radius: var(--radius-sm); margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
                    <span style="color: var(--text-secondary); font-size: 0.9rem;">Rate per hour:</span>
                    <strong id="modal_rateDisplay" style="color: var(--accent-emerald); font-size: 1.1rem;"></strong>
                </div>

                <div style="display: flex; gap: 12px;">
                    <button type="button" id="cancelBooking" class="btn btn-secondary btn-block">Cancel</button>
                    <button type="submit" class="btn btn-primary btn-block">Confirm &amp; Park</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Footer -->
    <footer>
        <div class="container">
            <p>Smart Parking Management System • Live Visualizer</p>
        </div>
    </footer>

    <!-- Scripts -->
    <script src="js/parking.js"></script>

</body>
</html>
