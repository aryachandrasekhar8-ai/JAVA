<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.smartparking.model.User" %>
<%@ page import="com.smartparking.model.ParkingTicket" %>
<%@ page import="com.smartparking.service.ParkingServiceImpl" %>
<%@ page import="java.util.List" %>
<%
    // Phase 4: Restrict dashboard access without login
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.html?error=" + java.net.URLEncoder.encode("Please log in to view your tickets.", "UTF-8"));
        return;
    }

    ParkingServiceImpl parkingService = ParkingServiceImpl.getInstance();
    List<ParkingTicket> tickets = parkingService.getTicketsByUsername(currentUser.getUsername());

    String paidParam = request.getParameter("paid");
    String paidTicket = request.getParameter("ticket");
    String paidAmount = request.getParameter("amount");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Parking Tickets &amp; Passes - Smart Parking</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

    <!-- Header Navigation -->
    <header class="navbar">
        <div class="container nav-container">
            <a href="dashboard.jsp" class="brand">
                <div class="brand-icon">🎫</div>
                <span>ParkSmart <small style="font-size: 0.75rem; color: var(--accent-cyan);">Passes</small></span>
            </a>
            <ul class="nav-links">
                <li><a href="dashboard.jsp" class="nav-link">Dashboard</a></li>
                <li><a href="parking-slots.jsp" class="nav-link">Interactive Lot</a></li>
                <li><a href="my-tickets.jsp" class="nav-link active">My Tickets</a></li>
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

        <% if ("true".equals(paidParam)) { %>
            <div class="alert alert-success">
                <span>✅</span>
                <div>
                    <strong>Payment Settled Successfully!</strong> Ticket 
                    <strong><%= paidTicket %></strong> has been closed. Final amount paid: 
                    <strong>₹<%= paidAmount %></strong>. The parking spot has been vacated.
                </div>
            </div>
        <% } %>

        <div class="section-header">
            <div>
                <h1 style="font-size: 1.8rem; font-weight: 700; margin-bottom: 6px;">
                    🎫 Digital Parking Tickets &amp; Invoices
                </h1>
                <p style="color: var(--text-secondary); font-size: 0.95rem;">
                    Active access passes, duration trackers, and billing receipts for <%= currentUser.getUsername() %>
                </p>
            </div>
            <a href="parking-slots.jsp" class="btn btn-primary btn-sm">+ Book Another Spot</a>
        </div>

        <% if (tickets.isEmpty()) { %>
            <div style="background: var(--bg-card); border: 1px dashed var(--border-color); border-radius: var(--radius-lg); padding: 50px 20px; text-align: center;">
                <div style="font-size: 3rem; margin-bottom: 12px;">🎟️</div>
                <h3 style="font-size: 1.3rem; margin-bottom: 8px;">No Parking Tickets Found</h3>
                <p style="color: var(--text-secondary); margin-bottom: 24px; font-size: 0.95rem;">
                    You do not have any active or previous parking reservations yet.
                </p>
                <a href="parking-slots.jsp" class="btn btn-primary">Book an Available Parking Slot Now</a>
            </div>
        <% } else { %>

            <div style="display: flex; flex-direction: column; gap: 16px;">
                <% for (ParkingTicket t : tickets) { 
                    boolean isActive = "ACTIVE".equals(t.getStatus());
                %>
                    <div class="ticket-card" style="<%= isActive ? "border-color: rgba(6, 182, 212, 0.4); box-shadow: var(--shadow-glow-cyan);" : "" %>">
                        <div>
                            <div style="display: flex; align-items: center; gap: 12px; margin-bottom: 10px;">
                                <span style="font-family: monospace; font-size: 1.15rem; font-weight: 800; color: var(--accent-cyan);">
                                    <%= t.getTicketId() %>
                                </span>
                                <% if (isActive) { %>
                                    <span class="slot-badge vacant">● ACTIVE PASS</span>
                                <% } else { %>
                                    <span class="slot-badge" style="background: rgba(148, 163, 184, 0.15); color: var(--text-secondary);">
                                        ✓ COMPLETED
                                    </span>
                                <% } %>
                                <span class="nav-badge" style="background: rgba(255,255,255,0.05); color: var(--text-primary); border-color: var(--border-color);">
                                    Bay <%= t.getSpotId() %>
                                </span>
                            </div>

                            <div class="ticket-details">
                                <div>
                                    <div class="detail-label">Vehicle Plate</div>
                                    <div class="detail-value"><%= t.getVehicleNumber() %></div>
                                </div>
                                <div>
                                    <div class="detail-label">Classification</div>
                                    <div class="detail-value"><%= t.getVehicleType() %></div>
                                </div>
                                <div>
                                    <div class="detail-label">Entry Timestamp</div>
                                    <div class="detail-value"><%= t.getFormattedEntryTime() %></div>
                                </div>
                                <div>
                                    <div class="detail-label">Exit Timestamp</div>
                                    <div class="detail-value"><%= t.getFormattedExitTime() %></div>
                                </div>
                                <div>
                                    <div class="detail-label"><%= isActive ? "Live Duration" : "Total Duration" %></div>
                                    <div class="detail-value <%= isActive ? "live-timer" : "" %>" 
                                         data-entry="<%= t.getFormattedEntryTime() %>" 
                                         style="color: var(--accent-emerald);">
                                        <%= t.getDurationMinutes() %> mins
                                    </div>
                                </div>
                                <div>
                                    <div class="detail-label">Rate / Hour</div>
                                    <div class="detail-value">₹<%= t.getHourlyRate() %></div>
                                </div>
                            </div>
                        </div>

                        <!-- Action / Checkout Column -->
                        <div style="text-align: right; min-width: 160px;">
                            <div style="font-size: 0.8rem; color: var(--text-muted); text-transform: uppercase;">
                                <%= isActive ? "Current Accrued Fee" : "Final Amount Paid" %>
                            </div>
                            <div style="font-size: 1.8rem; font-weight: 800; color: <%= isActive ? "var(--accent-amber)" : "var(--accent-emerald)" %>; margin-bottom: 10px;">
                                ₹<%= t.getTotalAmount() %>
                            </div>

                            <% if (isActive) { %>
                                <form action="checkout" method="POST" style="margin: 0;">
                                    <input type="hidden" name="ticketId" value="<%= t.getTicketId() %>">
                                    <button type="submit" class="btn btn-primary btn-sm btn-block">
                                        💳 Checkout &amp; Pay
                                    </button>
                                </form>
                            <% } else { %>
                                <span style="font-size: 0.82rem; color: var(--accent-emerald); font-weight: 600;">
                                    ✓ PAID &amp; CLOSED
                                </span>
                            <% } %>
                        </div>
                    </div>
                <% } %>
            </div>

        <% } %>

    </main>

    <!-- Footer -->
    <footer>
        <div class="container">
            <p>Smart Parking Management System • Digital Tickets &amp; Billing Invoices</p>
        </div>
    </footer>

    <!-- Scripts -->
    <script src="js/parking.js"></script>

</body>
</html>
