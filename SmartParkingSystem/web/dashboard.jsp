<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.smartparking.model.User" %>
<%@ page import="com.smartparking.model.ParkingTicket" %>
<%@ page import="com.smartparking.model.ParkingSpot" %>
<%@ page import="com.smartparking.service.ParkingServiceImpl" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.List" %>
<%
    // =========================================================================
    // Phase 4: Restrict dashboard access without login (Session Authentication)
    // =========================================================================
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.html?error=" + java.net.URLEncoder.encode("Access denied! Please login first.", "UTF-8"));
        return;
    }

    ParkingServiceImpl parkingService = ParkingServiceImpl.getInstance();
    Map<String, Object> stats = parkingService.getDashboardStatistics();
    ParkingTicket activeTicket = parkingService.getActiveTicketForUser(currentUser.getUsername());
    List<ParkingSpot> availableSpots = parkingService.getAvailableSpots();

    String bookedParam = request.getParameter("booked");
    String bookedSpot = request.getParameter("spot");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Driver Dashboard - Smart Parking Management</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

    <!-- Header Navigation -->
    <header class="navbar">
        <div class="container nav-container">
            <a href="dashboard.jsp" class="brand">
                <div class="brand-icon">🅿️</div>
                <span>ParkSmart <small style="font-size: 0.75rem; color: var(--accent-cyan);">Dashboard</small></span>
            </a>
            <ul class="nav-links">
                <li><a href="dashboard.jsp" class="nav-link active">Dashboard</a></li>
                <li><a href="parking-slots.jsp" class="nav-link">Interactive Lot</a></li>
                <li><a href="my-tickets.jsp" class="nav-link">My Tickets</a></li>
                <li>
                    <span style="font-size: 0.85rem; color: var(--text-secondary); margin-right: 4px;">
                        Logged in as: <strong style="color: var(--text-primary);"><%= currentUser.getUsername() %></strong>
                        <span class="nav-badge" style="margin-left: 6px;"><%= currentUser.getRole() %></span>
                    </span>
                </li>
                <!-- Phase 4: Logout trigger calling LogoutServlet -->
                <li><a href="logout" class="btn btn-secondary btn-sm" style="color: var(--accent-rose); border-color: rgba(244,63,94,0.3);">Sign Out 🚪</a></li>
            </ul>
        </div>
    </header>

    <!-- Main Content -->
    <main class="container" style="padding-top: 36px; padding-bottom: 60px;">

        <!-- Success Notification Banner -->
        <% if ("true".equals(bookedParam)) { %>
            <div class="alert alert-success">
                <span>🎉</span>
                <div>
                    <strong>Parking Spot Reserved!</strong> You have successfully booked spot 
                    <strong><%= (bookedSpot != null ? bookedSpot : "") %></strong>. Your active parking timer has begun.
                </div>
            </div>
        <% } %>

        <!-- User Profile Banner -->
        <div style="background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-lg); padding: 28px; margin-bottom: 32px; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 20px;">
            <div>
                <span class="hero-pill" style="margin-bottom: 10px;">Phase 4: HttpSession Active</span>
                <h1 style="font-size: 1.8rem; font-weight: 700; margin-bottom: 6px;">
                    Welcome back, <%= currentUser.getFullName() != null ? currentUser.getFullName() : currentUser.getUsername() %>! 👋
                </h1>
                <p style="color: var(--text-secondary); font-size: 0.95rem;">
                    Registered Vehicle: <strong style="color: var(--accent-cyan);"><%= currentUser.getVehicleNumber() %></strong> 
                    • Type: <strong><%= currentUser.getVehicleType() %></strong> 
                    • Email: <strong><%= currentUser.getEmail() %></strong>
                </p>
            </div>
            <div style="display: flex; gap: 12px; flex-wrap: wrap;">
                <a href="parking-slots.jsp" class="btn btn-primary">
                    🗺️ Explore 2D Parking Grid
                </a>
                <a href="my-tickets.jsp" class="btn btn-secondary">
                    📜 View Parking Pass History
                </a>
            </div>
        </div>

        <!-- Real-Time Facility Metrics -->
        <section class="metrics-grid">
            <div class="metric-card">
                <div class="metric-icon emerald">🟢</div>
                <div class="metric-value"><%= stats.get("availableSpots") %></div>
                <div class="metric-label">Available Spots Right Now</div>
            </div>
            <div class="metric-card">
                <div class="metric-icon rose">🔴</div>
                <div class="metric-value"><%= stats.get("occupiedSpots") %></div>
                <div class="metric-label">Occupied Parking Slots</div>
            </div>
            <div class="metric-card">
                <div class="metric-icon cyan">⚡</div>
                <div class="metric-value"><%= stats.get("evAvailable") %> / <%= stats.get("evTotal") %></div>
                <div class="metric-label">EV Charging Ports Available</div>
            </div>
            <div class="metric-card">
                <div class="metric-icon amber">📈</div>
                <div class="metric-value"><%= stats.get("occupancyRate") %>%</div>
                <div class="metric-label">Current Facility Occupancy</div>
            </div>
        </section>

        <!-- Active Parking Session (If driver currently has a car parked) -->
        <% if (activeTicket != null) { %>
            <div style="background: linear-gradient(135deg, rgba(6, 182, 212, 0.12), rgba(15, 23, 42, 0.9)); border: 1px solid rgba(6, 182, 212, 0.4); border-radius: var(--radius-lg); padding: 28px; margin-bottom: 36px; box-shadow: var(--shadow-glow-cyan);">
                <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; margin-bottom: 20px;">
                    <div>
                        <span class="nav-badge" style="background: rgba(6,182,212,0.2); color: var(--accent-cyan); border-color: rgba(6,182,212,0.4);">
                            🟢 SESSION IN PROGRESS
                        </span>
                        <h2 style="font-size: 1.5rem; font-weight: 700; margin-top: 8px;">
                            Active Parking Session at Spot <%= activeTicket.getSpotId() %>
                        </h2>
                    </div>
                    <form action="checkout" method="POST" style="margin: 0;">
                        <input type="hidden" name="ticketId" value="<%= activeTicket.getTicketId() %>">
                        <button type="submit" class="btn btn-danger" style="padding: 12px 24px; font-size: 0.95rem;">
                            🏁 End Session &amp; Checkout
                        </button>
                    </form>
                </div>

                <div class="ticket-details" style="background: rgba(0,0,0,0.2); padding: 20px; border-radius: var(--radius-md);">
                    <div>
                        <div class="detail-label">Ticket ID</div>
                        <div class="detail-value" style="color: var(--accent-cyan); font-family: monospace;"><%= activeTicket.getTicketId() %></div>
                    </div>
                    <div>
                        <div class="detail-label">Vehicle Number</div>
                        <div class="detail-value"><%= activeTicket.getVehicleNumber() %> (<%= activeTicket.getVehicleType() %>)</div>
                    </div>
                    <div>
                        <div class="detail-label">Entry Timestamp</div>
                        <div class="detail-value"><%= activeTicket.getFormattedEntryTime() %></div>
                    </div>
                    <div>
                        <div class="detail-label">Live Elapsed Time</div>
                        <div class="detail-value live-timer" data-entry="<%= activeTicket.getFormattedEntryTime() %>" style="color: var(--accent-emerald);">
                            Calculating...
                        </div>
                    </div>
                    <div>
                        <div class="detail-label">Hourly Tariff</div>
                        <div class="detail-value">₹<%= activeTicket.getHourlyRate() %>/hr</div>
                    </div>
                </div>
            </div>
        <% } else { %>
            <!-- Quick Booking Card if no active session -->
            <div class="parking-section">
                <div class="section-header">
                    <div>
                        <h2 class="section-title">⚡ Quick Spot Reservation</h2>
                        <p style="color: var(--text-secondary); font-size: 0.9rem;">
                            Select an available spot to initiate smart automated parking
                        </p>
                    </div>
                    <a href="parking-slots.jsp" class="btn btn-secondary btn-sm">Full Visual Map ↗</a>
                </div>

                <form action="book-slot" method="POST" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; align-items: flex-end;">
                    <div class="form-group" style="margin-bottom: 0;">
                        <label class="form-label">Available Spot</label>
                        <select name="spotId" class="form-control" required style="cursor: pointer;">
                            <option value="">-- Choose Vacant Spot --</option>
                            <% for (ParkingSpot spot : availableSpots) { %>
                                <option value="<%= spot.getSpotId() %>">
                                    <%= spot.getSpotId() %> (<%= spot.getZone() %> - <%= spot.getSpotType() %>) - ₹<%= spot.getHourlyRate() %>/hr <%= spot.isHasEvCharger() ? "[⚡ EV]" : "" %>
                                </option>
                            <% } %>
                        </select>
                    </div>

                    <div class="form-group" style="margin-bottom: 0;">
                        <label class="form-label">Vehicle Plate</label>
                        <input type="text" name="vehicleNumber" class="form-control" 
                               value="<%= currentUser.getVehicleNumber() %>" required style="text-transform: uppercase;">
                    </div>

                    <div class="form-group" style="margin-bottom: 0;">
                        <label class="form-label">Vehicle Type</label>
                        <input type="text" name="vehicleType" class="form-control" 
                               value="<%= currentUser.getVehicleType() %>" readonly style="opacity: 0.85;">
                    </div>

                    <button type="submit" class="btn btn-primary" style="height: 46px;">
                        🅿️ Confirm Reservation
                    </button>
                </form>
            </div>
        <% } %>

        <!-- Recent Activity & Quick Navigation -->
        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 24px;">
            <div style="background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-md); padding: 24px;">
                <h3 style="font-size: 1.15rem; font-weight: 700; margin-bottom: 12px; color: var(--accent-cyan);">
                    🚗 2D Smart Floor Guide
                </h3>
                <p style="color: var(--text-secondary); font-size: 0.88rem; margin-bottom: 18px;">
                    Explore multi-tier layout including Floor 1 (Compact &amp; Sedan), Floor 2 (EV Fast Chargers &amp; Two-Wheelers), and Floor 3 (VIP Valet).
                </p>
                <a href="parking-slots.jsp" class="btn btn-secondary btn-block">Open Interactive 2D Lot</a>
            </div>

            <div style="background: var(--bg-card); border: 1px solid var(--border-color); border-radius: var(--radius-md); padding: 24px;">
                <h3 style="font-size: 1.15rem; font-weight: 700; margin-bottom: 12px; color: var(--accent-emerald);">
                    🎫 Ticket History &amp; Receipts
                </h3>
                <p style="color: var(--text-secondary); font-size: 0.88rem; margin-bottom: 18px;">
                    Review your parking session history, duration summaries, paid fee invoices, and download simulated digital passes.
                </p>
                <a href="my-tickets.jsp" class="btn btn-secondary btn-block">Open Ticket Vault</a>
            </div>
        </div>

    </main>

    <!-- Footer -->
    <footer>
        <div class="container">
            <p>Smart Parking Management System • Protected Session Page (Phase 4 JSP)</p>
        </div>
    </footer>

    <!-- Scripts -->
    <script src="js/parking.js"></script>

</body>
</html>
