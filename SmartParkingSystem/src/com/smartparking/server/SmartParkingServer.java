package com.smartparking.server;

import com.smartparking.exception.AuthenticationException;
import com.smartparking.exception.InvalidInputException;
import com.smartparking.exception.SlotUnavailableException;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.User;
import com.smartparking.service.ParkingService;
import com.smartparking.service.ParkingServiceImpl;
import com.smartparking.service.UserService;
import com.smartparking.service.UserServiceImpl;
import com.smartparking.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * Built-in Standalone Web Server for Smart Parking Management System.
 * Powered by standard Java SE (com.sun.net.httpserver).
 * Enables 1-click execution in VS Code without requiring external Tomcat installations,
 * while mirroring exact Servlet and Session behavior.
 */
public class SmartParkingServer {

    private static final int DEFAULT_PORT = 8080;
    private static final long SESSION_TIMEOUT_MILLIS = 30L * 60L * 1000L;
    private static final UserService userService = UserServiceImpl.getInstance();
    private static final ParkingService parkingService = ParkingServiceImpl.getInstance();
    private static final Map<String, User> sessionStore = new ConcurrentHashMap<>();
    private static final Map<String, Long> sessionLastAccess = new ConcurrentHashMap<>();

    private static Path webDir;

    public static void main(String[] args) throws IOException {
        // Resolve web directory relative to working dir
        Path cwd = Paths.get("").toAbsolutePath();
        if (Files.exists(cwd.resolve("web"))) {
            webDir = cwd.resolve("web");
        } else if (Files.exists(cwd.resolve("SmartParkingSystem/web"))) {
            webDir = cwd.resolve("SmartParkingSystem/web");
        } else {
            throw new IllegalStateException("Could not find the web folder. Run this application from the SmartParkingSystem project folder.");
        }

        int port = configuredPort();
        HttpServer server;
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (BindException e) {
            boolean explicitlyConfigured = System.getenv("SMART_PARKING_PORT") != null
                    && !System.getenv("SMART_PARKING_PORT").trim().isEmpty();
            if (!explicitlyConfigured && port == DEFAULT_PORT) {
                server = null;
                for (int candidate = DEFAULT_PORT + 1; candidate <= DEFAULT_PORT + 10; candidate++) {
                    try {
                        server = HttpServer.create(new InetSocketAddress(candidate), 0);
                        port = candidate;
                        System.out.println("Port 8080 is busy; using port " + port + " instead.");
                        break;
                    } catch (BindException ignored) {
                        // Try the next local port.
                    }
                }
                if (server == null) {
                    System.err.println("Ports 8080 through 8090 are already in use. Close the other server or set SMART_PARKING_PORT to another free port.");
                    return;
                }
            } else {
                System.err.println("Port " + port + " is already in use. Close the other server or set SMART_PARKING_PORT to another free port, for example 8081.");
                return;
            }
        }
        server.setExecutor(Executors.newFixedThreadPool(10));

        // Routes
        server.createContext("/", new StaticFileHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/logout", new LogoutHandler());
        server.createContext("/dashboard.jsp", new DashboardHandler());
        server.createContext("/parking-slots.jsp", new ParkingSlotsHandler());
        server.createContext("/my-tickets.jsp", new MyTicketsHandler());
        server.createContext("/book-slot", new BookingHandler());
        server.createContext("/checkout", new CheckoutHandler());
        server.createContext("/api/slots", new SlotApiHandler());

        server.start();

        System.out.println("==================================================================");
        System.out.println("  🅿️ SMART PARKING MANAGEMENT SYSTEM IS RUNNING!");
        System.out.println("  🌐 Open in your browser: http://localhost:" + port);
        System.out.println("  📁 Root directory: " + webDir.toAbsolutePath());
        System.out.println("  👤 Demo Accounts: sarah / sarah123 | alex_ev / alex123 | admin / admin123");
        System.out.println("==================================================================");
    }

    private static int configuredPort() {
        String value = System.getenv("SMART_PARKING_PORT");
        if (value == null || value.trim().isEmpty()) return DEFAULT_PORT;
        try {
            int port = Integer.parseInt(value.trim());
            if (port < 1024 || port > 65535) throw new NumberFormatException();
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("SMART_PARKING_PORT must be a number from 1024 to 65535.");
        }
    }

    // --- SESSION HELPERS ---
    private static String getSessionId(HttpExchange exchange) {
        List<String> cookies = exchange.getRequestHeaders().get("Cookie");
        if (cookies != null) {
            for (String cookieHeader : cookies) {
                String[] parts = cookieHeader.split(";");
                for (String part : parts) {
                    String[] kv = part.trim().split("=", 2);
                    if (kv.length == 2 && "JSESSIONID".equalsIgnoreCase(kv[0])) {
                        return kv[1];
                    }
                }
            }
        }
        return null;
    }

    private static User getAuthenticatedUser(HttpExchange exchange) {
        String sessionId = getSessionId(exchange);
        if (sessionId == null) return null;
        Long lastAccess = sessionLastAccess.get(sessionId);
        if (lastAccess == null || System.currentTimeMillis() - lastAccess > SESSION_TIMEOUT_MILLIS) {
            sessionStore.remove(sessionId);
            sessionLastAccess.remove(sessionId);
            return null;
        }
        User user = sessionStore.get(sessionId);
        if (user == null) {
            sessionLastAccess.remove(sessionId);
            return null;
        }
        sessionLastAccess.put(sessionId, System.currentTimeMillis());
        return user;
    }

    private static void setSessionCookie(HttpExchange exchange, String sessionId) {
        exchange.getResponseHeaders().set("Set-Cookie", "JSESSIONID=" + sessionId + "; Path=/; HttpOnly; SameSite=Lax");
    }

    private static void startSession(HttpExchange exchange, User user) {
        String previousId = getSessionId(exchange);
        if (previousId != null) {
            sessionStore.remove(previousId);
            sessionLastAccess.remove(previousId);
        }
        String sessionId = UUID.randomUUID().toString();
        sessionStore.put(sessionId, user);
        sessionLastAccess.put(sessionId, System.currentTimeMillis());
        setSessionCookie(exchange, sessionId);
    }

    private static void clearSessionCookie(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Set-Cookie", "JSESSIONID=deleted; Path=/; HttpOnly; SameSite=Lax; Expires=Thu, 01 Jan 1970 00:00:00 GMT");
    }

    private static void sendMethodNotAllowed(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Allow", "GET, POST");
        byte[] bytes = "Method not allowed".getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(405, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
    }

    private static String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    // --- FORM PARSING ---
    private static Map<String, String> parseFormData(HttpExchange exchange) throws IOException {
        Map<String, String> params = new HashMap<>();
        try (InputStream is = exchange.getRequestBody();
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
            if (body.length() > 0) {
                String[] pairs = body.toString().split("&");
                for (String pair : pairs) {
                    String[] kv = pair.split("=", 2);
                    String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8.toString());
                    String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8.toString()) : "";
                    params.put(key, value);
                }
            }
        }
        return params;
    }

    private static Map<String, String> parseQueryParams(HttpExchange exchange) {
        Map<String, String> params = new HashMap<>();
        String query = exchange.getRequestURI().getQuery();
        if (query != null && !query.isEmpty()) {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                String[] kv = pair.split("=", 2);
                try {
                    String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8.toString());
                    String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8.toString()) : "";
                    params.put(key, value);
                } catch (Exception ignored) {}
            }
        }
        return params;
    }

    private static void sendRedirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.getResponseHeaders().set("Cache-Control", "no-cache, no-store, must-revalidate");
        exchange.getResponseHeaders().set("Pragma", "no-cache");
        exchange.getResponseHeaders().set("Expires", "0");
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private static void sendHtml(HttpExchange exchange, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("X-Frame-Options", "DENY");
        exchange.getResponseHeaders().set("Referrer-Policy", "strict-origin-when-cross-origin");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache, no-store, must-revalidate");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // ==========================================
    // HANDLERS
    // ==========================================

    /** Serves HTML, CSS, JS static files */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String uriPath = exchange.getRequestURI().getPath();
            if (uriPath.equals("/") || uriPath.isEmpty()) {
                uriPath = "/index.html";
            }

            Path filePath = webDir.resolve(uriPath.substring(1)).normalize();
            String lowerPath = uriPath.toLowerCase(Locale.ROOT);
            if (!filePath.startsWith(webDir) || lowerPath.startsWith("/web-inf/") || lowerPath.startsWith("/meta-inf/")
                    || lowerPath.endsWith(".class") || lowerPath.endsWith(".java")
                    || !Files.exists(filePath) || Files.isDirectory(filePath)) {
                String notFound = "<h1>404 Not Found</h1><p>File not found: " + uriPath + "</p>";
                exchange.sendResponseHeaders(404, notFound.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound.getBytes());
                }
                return;
            }

            String contentType = "text/plain";
            if (uriPath.endsWith(".html")) contentType = "text/html; charset=UTF-8";
            else if (uriPath.endsWith(".css")) contentType = "text/css; charset=UTF-8";
            else if (uriPath.endsWith(".js")) contentType = "application/javascript; charset=UTF-8";
            else if (uriPath.endsWith(".json")) contentType = "application/json; charset=UTF-8";
            else if (uriPath.endsWith(".png")) contentType = "image/png";

            byte[] bytes = Files.readAllBytes(filePath);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    /** Phase 4: Login Processing & Session Tracking */
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("/login.html".equals(exchange.getRequestURI().getPath())) {
                new StaticFileHandler().handle(exchange);
                return;
            }
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                User user = getAuthenticatedUser(exchange);
                if (user != null) {
                    sendRedirect(exchange, "/dashboard.jsp");
                } else {
                    sendRedirect(exchange, "/login.html");
                }
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { sendMethodNotAllowed(exchange); return; }

            Map<String, String> form = parseFormData(exchange);
            String username = form.get("username");
            String password = form.get("password");

            try {
                User user = userService.authenticate(username, password);
                startSession(exchange, user);
                sendRedirect(exchange, "/dashboard.jsp");
            } catch (AuthenticationException e) {
                String error = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8.toString());
                sendRedirect(exchange, "/login.html?error=" + error);
            } catch (Exception e) {
                String error = URLEncoder.encode("Login error: " + e.getMessage(), StandardCharsets.UTF_8.toString());
                sendRedirect(exchange, "/login.html?error=" + error);
            }
        }
    }

    /** Phase 4: Registration Processing */
    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("/register.html".equals(exchange.getRequestURI().getPath())) {
                new StaticFileHandler().handle(exchange);
                return;
            }
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendRedirect(exchange, "/register.html");
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { sendMethodNotAllowed(exchange); return; }

            Map<String, String> form = parseFormData(exchange);
            User newUser = new User(
                    form.get("username"),
                    form.get("password"),
                    form.get("fullName"),
                    form.get("email"),
                    form.get("phoneNumber"),
                    form.get("vehicleNumber"),
                    form.get("vehicleType"),
                    "DRIVER"
            );

            try {
                userService.register(newUser);
                startSession(exchange, newUser);
                sendRedirect(exchange, "/dashboard.jsp?welcome=true");
            } catch (InvalidInputException e) {
                String error = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8.toString());
                sendRedirect(exchange, "/register.html?error=" + error);
            } catch (Exception e) {
                String error = URLEncoder.encode("Registration error: " + e.getMessage(), StandardCharsets.UTF_8.toString());
                sendRedirect(exchange, "/register.html?error=" + error);
            }
        }
    }

    /** Phase 4: Logout and Session Invalidation */
    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String sessionId = getSessionId(exchange);
            if (sessionId != null) {
                sessionStore.remove(sessionId);
                sessionLastAccess.remove(sessionId);
            }
            clearSessionCookie(exchange);
            sendRedirect(exchange, "/login.html?loggedOut=true");
        }
    }

    /** Phase 4: Protected Dashboard */
    static class DashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = getAuthenticatedUser(exchange);
            if (user == null) {
                sendRedirect(exchange, "/login.html?error=" + URLEncoder.encode("Access denied. Please log in first.", StandardCharsets.UTF_8.toString()));
                return;
            }

            Map<String, Object> stats = parkingService.getDashboardStatistics();
            ParkingTicket activeTicket = parkingService.getActiveTicketForUser(user.getUsername());
            List<ParkingSpot> availableSpots = parkingService.getAvailableSpots();
            Map<String, String> q = parseQueryParams(exchange);

            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            html.append("<title>Driver Dashboard - Smart Parking</title><link rel='stylesheet' href='css/style.css'></head><body>");

            // Navbar
            html.append("<header class='navbar'><div class='container nav-container'>");
            html.append("<a href='dashboard.jsp' class='brand'><div class='brand-icon'>🅿️</div><span>ParkSmart <small style='font-size:0.75rem; color:var(--accent-cyan);'>Dashboard</small></span></a>");
            html.append("<ul class='nav-links'>");
            html.append("<li><a href='dashboard.jsp' class='nav-link active'>Dashboard</a></li>");
            html.append("<li><a href='parking-slots.jsp' class='nav-link'>Interactive Lot</a></li>");
            html.append("<li><a href='my-tickets.jsp' class='nav-link'>My Tickets</a></li>");
            html.append("<li><span style='font-size:0.85rem; color:var(--text-secondary);'>Logged in: <strong style='color:#fff;'>").append(escapeHtml(user.getUsername())).append("</strong> <span class='nav-badge'>").append(escapeHtml(user.getRole())).append("</span></span></li>");
            html.append("<li><a href='logout' class='btn btn-secondary btn-sm' style='color:var(--accent-rose);'>Sign Out 🚪</a></li>");
            html.append("</ul></div></header>");

            // Container
            html.append("<main class='container' style='padding-top:36px; padding-bottom:60px;'>");

            if ("true".equals(q.get("booked"))) {
                html.append("<div class='alert alert-success'><span>🎉</span><div><strong>Spot Reserved!</strong> You have booked spot <strong>")
                    .append(escapeHtml(q.get("spot") != null ? q.get("spot") : "")).append("</strong>. Parking session has begun.</div></div>");
            }
            if ("true".equals(q.get("welcome"))) {
                html.append("<div class='alert alert-info'><span>👋</span><div><strong>Welcome to ParkSmart!</strong> Your vehicle has been registered and you are now signed in.</div></div>");
            }

            // Welcome banner
            html.append("<div style='background:var(--bg-card); border:1px solid var(--border-color); border-radius:var(--radius-lg); padding:28px; margin-bottom:32px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:20px;'>");
            html.append("<div><span class='hero-pill' style='margin-bottom:10px;'>Phase 4: Secure Session Active</span>");
            html.append("<h1 style='font-size:1.8rem; font-weight:700; margin-bottom:6px;'>Welcome back, ").append(escapeHtml(user.getFullName() != null ? user.getFullName() : user.getUsername())).append("! 👋</h1>");
            html.append("<p style='color:var(--text-secondary); font-size:0.95rem;'>Vehicle Plate: <strong style='color:var(--accent-cyan);'>").append(escapeHtml(user.getVehicleNumber())).append("</strong> • Classification: <strong>").append(escapeHtml(user.getVehicleType())).append("</strong> • Email: <strong>").append(escapeHtml(user.getEmail())).append("</strong></p>");
            html.append("</div>");
            html.append("<div style='display:flex; gap:12px; flex-wrap:wrap;'><a href='parking-slots.jsp' class='btn btn-primary'>🗺️ Explore 2D Lot</a><a href='my-tickets.jsp' class='btn btn-secondary'>📜 Pass History</a></div>");
            html.append("</div>");

            // Metrics Grid
            html.append("<section class='metrics-grid'>");
            html.append("<div class='metric-card'><div class='metric-icon emerald'>🟢</div><div class='metric-value'>").append(stats.get("availableSpots")).append("</div><div class='metric-label'>Available Spots Right Now</div></div>");
            html.append("<div class='metric-card'><div class='metric-icon rose'>🔴</div><div class='metric-value'>").append(stats.get("occupiedSpots")).append("</div><div class='metric-label'>Occupied Parking Slots</div></div>");
            html.append("<div class='metric-card'><div class='metric-icon cyan'>⚡</div><div class='metric-value'>").append(stats.get("evAvailable")).append(" / ").append(stats.get("evTotal")).append("</div><div class='metric-label'>EV Charging Ports Available</div></div>");
            html.append("<div class='metric-card'><div class='metric-icon amber'>📈</div><div class='metric-value'>").append(stats.get("occupancyRate")).append("%</div><div class='metric-label'>Current Facility Occupancy</div></div>");
            html.append("</section>");

            // Active Session or Quick Booking
            if (activeTicket != null) {
                html.append("<div style='background:linear-gradient(135deg, rgba(6,182,212,0.12), rgba(15,23,42,0.9)); border:1px solid rgba(6,182,212,0.4); border-radius:var(--radius-lg); padding:28px; margin-bottom:36px;'>");
                html.append("<div style='display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:16px; margin-bottom:20px;'>");
                html.append("<div><span class='nav-badge' style='background:rgba(6,182,212,0.2); color:var(--accent-cyan);'>🟢 SESSION IN PROGRESS</span><h2 style='font-size:1.5rem; font-weight:700; margin-top:8px;'>Active Parking Session at Spot ").append(activeTicket.getSpotId()).append("</h2></div>");
                html.append("<form action='checkout' method='POST' style='margin:0;'><input type='hidden' name='ticketId' value='").append(activeTicket.getTicketId()).append("'><button type='submit' class='btn btn-danger'>🏁 End Session &amp; Checkout</button></form>");
                html.append("</div>");
                html.append("<div class='ticket-details' style='background:rgba(0,0,0,0.2); padding:20px; border-radius:var(--radius-md);'>");
                html.append("<div><div class='detail-label'>Ticket ID</div><div class='detail-value' style='color:var(--accent-cyan); font-family:monospace;'>").append(activeTicket.getTicketId()).append("</div></div>");
                html.append("<div><div class='detail-label'>Vehicle Number</div><div class='detail-value'>").append(activeTicket.getVehicleNumber()).append(" (").append(activeTicket.getVehicleType()).append(")</div></div>");
                html.append("<div><div class='detail-label'>Entry Timestamp</div><div class='detail-value'>").append(activeTicket.getFormattedEntryTime()).append("</div></div>");
                html.append("<div><div class='detail-label'>Live Elapsed Time</div><div class='detail-value live-timer' data-entry='").append(activeTicket.getFormattedEntryTime()).append("' style='color:var(--accent-emerald);'>Calculating...</div></div>");
                html.append("<div><div class='detail-label'>Hourly Tariff</div><div class='detail-value'>₹").append(activeTicket.getHourlyRate()).append("/hr</div></div>");
                html.append("</div></div>");
            } else {
                html.append("<div class='parking-section'><div class='section-header'><div><h2 class='section-title'>⚡ Quick Spot Reservation</h2><p style='color:var(--text-secondary); font-size:0.9rem;'>Select an available spot to initiate smart automated parking</p></div><a href='parking-slots.jsp' class='btn btn-secondary btn-sm'>Full Visual Map ↗</a></div>");
                html.append("<form action='book-slot' method='POST' style='display:grid; grid-template-columns:repeat(auto-fit, minmax(220px, 1fr)); gap:16px; align-items:flex-end;'>");
                html.append("<div class='form-group' style='margin-bottom:0;'><label class='form-label'>Available Spot</label><select name='spotId' class='form-control' required style='cursor:pointer;'><option value=''>-- Choose Vacant Spot --</option>");
                for (ParkingSpot s : availableSpots) {
                    html.append("<option value='").append(escapeHtml(s.getSpotId())).append("'>").append(escapeHtml(s.getSpotId())).append(" (").append(escapeHtml(s.getZone())).append(" - ").append(escapeHtml(s.getSpotType())).append(") - ₹").append(s.getHourlyRate()).append("/hr").append(s.isHasEvCharger() ? " [⚡ EV]" : "").append("</option>");
                }
                html.append("</select></div>");
                html.append("<div class='form-group' style='margin-bottom:0;'><label class='form-label'>Vehicle Plate</label><input type='text' name='vehicleNumber' class='form-control' value='").append(escapeHtml(user.getVehicleNumber())).append("' required style='text-transform:uppercase;'></div>");
                html.append("<div class='form-group' style='margin-bottom:0;'><label class='form-label'>Vehicle Type</label><input type='text' name='vehicleType' class='form-control' value='").append(escapeHtml(user.getVehicleType())).append("' readonly style='opacity:0.85;'></div>");
                html.append("<button type='submit' class='btn btn-primary' style='height:46px;'>🅿️ Confirm Reservation</button></form></div>");
            }

            // Quick navigation
            html.append("<div style='display:grid; grid-template-columns:repeat(auto-fit, minmax(320px, 1fr)); gap:24px;'>");
            html.append("<div style='background:var(--bg-card); border:1px solid var(--border-color); border-radius:var(--radius-md); padding:24px;'><h3 style='font-size:1.15rem; font-weight:700; margin-bottom:12px; color:var(--accent-cyan);'>🚗 2D Smart Floor Guide</h3><p style='color:var(--text-secondary); font-size:0.88rem; margin-bottom:18px;'>Explore multi-tier layout including Floor 1 (Compact &amp; Sedan), Floor 2 (EV Fast Chargers &amp; Two-Wheelers), and Floor 3 (VIP Valet).</p><a href='parking-slots.jsp' class='btn btn-secondary btn-block'>Open Interactive 2D Lot</a></div>");
            html.append("<div style='background:var(--bg-card); border:1px solid var(--border-color); border-radius:var(--radius-md); padding:24px;'><h3 style='font-size:1.15rem; font-weight:700; margin-bottom:12px; color:var(--accent-emerald);'>🎫 Ticket History &amp; Receipts</h3><p style='color:var(--text-secondary); font-size:0.88rem; margin-bottom:18px;'>Review your parking session history, duration summaries, paid fee invoices, and download simulated digital passes.</p><a href='my-tickets.jsp' class='btn btn-secondary btn-block'>Open Ticket Vault</a></div>");
            html.append("</div>");

            html.append("</main><footer><div class='container'><p>Smart Parking Management System • Protected Session Page</p></div></footer>");
            html.append("<script src='js/parking.js'></script></body></html>");

            sendHtml(exchange, html.toString());
        }
    }

    /** Phase 4: Protected Interactive 2D Parking Bay */
    static class ParkingSlotsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = getAuthenticatedUser(exchange);
            if (user == null) {
                sendRedirect(exchange, "/login.html?error=" + URLEncoder.encode("Please log in to view parking slots.", StandardCharsets.UTF_8.toString()));
                return;
            }

            List<ParkingSpot> spots = parkingService.getAllSpots();
            Map<String, String> q = parseQueryParams(exchange);

            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            html.append("<title>2D Smart Parking Lot - Live Grid</title><link rel='stylesheet' href='css/style.css'></head><body>");

            // Navbar
            html.append("<header class='navbar'><div class='container nav-container'>");
            html.append("<a href='dashboard.jsp' class='brand'><div class='brand-icon'>🗺️</div><span>ParkSmart <small style='font-size:0.75rem; color:var(--accent-cyan);'>2D Lot</small></span></a>");
            html.append("<ul class='nav-links'>");
            html.append("<li><a href='dashboard.jsp' class='nav-link'>Dashboard</a></li>");
            html.append("<li><a href='parking-slots.jsp' class='nav-link active'>Interactive Lot</a></li>");
            html.append("<li><a href='my-tickets.jsp' class='nav-link'>My Tickets</a></li>");
            html.append("<li><span style='font-size:0.85rem; color:var(--text-secondary);'>").append(escapeHtml(user.getUsername())).append("</span></li>");
            html.append("<li><a href='logout' class='btn btn-secondary btn-sm' style='color:var(--accent-rose);'>Sign Out 🚪</a></li>");
            html.append("</ul></div></header>");

            html.append("<main class='container' style='padding-top:36px; padding-bottom:60px;'>");

            if (q.containsKey("error")) {
                html.append("<div class='alert alert-error'><span>⚠️</span><div>").append(escapeHtml(q.get("error"))).append("</div></div>");
            }

            html.append("<div class='section-header'><div><h1 style='font-size:1.8rem; font-weight:700; margin-bottom:6px;'>🅿️ Multi-Level 2D Parking Bay</h1><p style='color:var(--text-secondary); font-size:0.95rem;'>Click any vacant (emerald) spot to instantly reserve it for your vehicle.</p></div>");
            html.append("<div class='parking-legend'><div class='legend-item'><span class='legend-dot vacant'></span> Vacant (Available)</div><div class='legend-item'><span class='legend-dot occupied'></span> Occupied</div><div class='legend-item'><span class='legend-dot ev'></span> EV Charging</div><div class='legend-item'><span class='legend-dot vip'></span> VIP / Valet</div></div></div>");

            // Filter Tabs
            html.append("<div class='tabs-nav'>");
            html.append("<button class='tab-btn active' data-filter='all'>🌐 All Bays (21 Spots)</button>");
            html.append("<button class='tab-btn' data-filter='floor-1'>🏢 Floor 1 (Standard &amp; SUV)</button>");
            html.append("<button class='tab-btn' data-filter='floor-2'>⚡ Floor 2 (EV &amp; Bikes)</button>");
            html.append("<button class='tab-btn' data-filter='floor-3'>⭐ Floor 3 (VIP Valet)</button>");
            html.append("<button class='tab-btn' data-filter='available'>🟢 Available Only</button>");
            html.append("<button class='tab-btn' data-filter='ev'>🔌 EV Charging Only</button>");
            html.append("</div>");

            // Grid
            html.append("<div class='slots-grid'>");
            for (ParkingSpot s : spots) {
                boolean isOcc = s.isOccupied();
                String statusClass = isOcc ? "occupied" : "vacant";
                String badgeText = isOcc ? "Occupied" : "Vacant";

                html.append("<div class='slot-card ").append(statusClass).append(s.isHasEvCharger() ? " is-ev" : "").append("' ")
                    .append("data-id='").append(escapeHtml(s.getSpotId())).append("' ")
                    .append("data-floor='").append(s.getFloor()).append("' ")
                    .append("data-zone='").append(escapeHtml(s.getZone())).append("' ")
                    .append("data-rate='").append(s.getHourlyRate()).append("' ")
                    .append("data-type='").append(escapeHtml(s.getSpotType())).append("' ")
                    .append("data-ev='").append(s.isHasEvCharger()).append("'>");

                html.append("<div class='slot-header'><span class='slot-id'>").append(escapeHtml(s.getSpotId())).append("</span><span class='slot-badge ").append(statusClass).append("'>").append(badgeText).append("</span></div>");
                html.append("<div class='slot-body'>");
                html.append("<div class='slot-type'>").append(s.isHasEvCharger() ? "⚡ EV Port" : "🚗 " + s.getSpotType()).append("</div>");
                html.append("<div style='font-size:0.75rem; color:var(--text-muted); margin-top:2px;'>").append(escapeHtml(s.getZone())).append(" • F").append(s.getFloor()).append("</div>");
                if (isOcc) {
                    html.append("<div class='slot-vehicle'>").append(escapeHtml(s.getCurrentVehicle() != null ? s.getCurrentVehicle() : "PARKED")).append("</div>");
                } else {
                    html.append("<div style='font-size:0.8rem; color:var(--accent-emerald); font-weight:600; margin-top:6px;'>Ready to Park</div>");
                }
                html.append("</div>");
                html.append("<div class='slot-footer'><span class='slot-rate'>₹").append(s.getHourlyRate()).append("/hr</span>");
                if (!isOcc) {
                    html.append("<span style='color:var(--accent-cyan); font-weight:600; font-size:0.78rem;'>Book ↗</span>");
                } else {
                    html.append("<span style='color:var(--text-muted); font-size:0.75rem;'>In Use</span>");
                }
                html.append("</div></div>");
            }
            html.append("</div>");

            // JSON API block
            html.append("<div style='margin-top:36px; padding:20px; background:var(--bg-card); border:1px solid var(--border-color); border-radius:var(--radius-md); display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:14px;'>");
            html.append("<div><strong style='color:var(--accent-cyan);'>📡 Live RESTful API Endpoint (Phase 3 &amp; 4 JSON):</strong><p style='color:var(--text-secondary); font-size:0.85rem; margin-top:4px;'>Access real-time parking telemetry structured in JSON: <code>GET /api/slots</code></p></div>");
            html.append("<a href='/api/slots' target='_blank' class='btn btn-secondary btn-sm'>View Raw JSON Output ↗</a></div>");

            html.append("</main>");

            // Modal
            html.append("<div id='bookingModal' class='modal-overlay'><div class='modal-content'>");
            html.append("<button id='closeModal' class='modal-close'>&times;</button>");
            html.append("<div style='text-align:center; margin-bottom:20px;'><div style='font-size:2.2rem; margin-bottom:6px;'>🅿️</div><h3 style='font-size:1.4rem; font-weight:700;'>Confirm Spot Reservation</h3><p style='color:var(--text-secondary); font-size:0.9rem;'>Allocate spot <strong id='modal_spotDisplay' style='color:var(--accent-cyan);'></strong></p></div>");
            html.append("<form action='book-slot' method='POST'>");
            html.append("<input type='hidden' id='modal_spotId' name='spotId' value=''>");
            html.append("<div class='form-group'><label class='form-label'>Vehicle License Plate</label><input type='text' name='vehicleNumber' class='form-control' value='").append(escapeHtml(user.getVehicleNumber())).append("' required style='text-transform:uppercase;'></div>");
            html.append("<div class='form-group'><label class='form-label'>Vehicle Classification</label><input type='text' name='vehicleType' class='form-control' value='").append(escapeHtml(user.getVehicleType())).append("' readonly style='opacity:0.85;'></div>");
            html.append("<div style='background:rgba(255,255,255,0.04); padding:14px; border-radius:var(--radius-sm); margin-bottom:20px; display:flex; justify-content:space-between; align-items:center;'><span style='color:var(--text-secondary); font-size:0.9rem;'>Rate per hour:</span><strong id='modal_rateDisplay' style='color:var(--accent-emerald); font-size:1.1rem;'></strong></div>");
            html.append("<div style='display:flex; gap:12px;'><button type='button' id='cancelBooking' class='btn btn-secondary btn-block'>Cancel</button><button type='submit' class='btn btn-primary btn-block'>Confirm &amp; Park</button></div>");
            html.append("</form></div></div>");

            html.append("<footer><div class='container'><p>Smart Parking Management System • Live Visualizer</p></div></footer>");
            html.append("<script src='js/parking.js'></script></body></html>");

            sendHtml(exchange, html.toString());
        }
    }

    /** Phase 4: Protected Ticket Vault */
    static class MyTicketsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = getAuthenticatedUser(exchange);
            if (user == null) {
                sendRedirect(exchange, "/login.html?error=" + URLEncoder.encode("Please log in to view your tickets.", StandardCharsets.UTF_8.toString()));
                return;
            }

            List<ParkingTicket> tickets = parkingService.getTicketsByUsername(user.getUsername());
            Map<String, String> q = parseQueryParams(exchange);

            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            html.append("<title>My Parking Tickets - Smart Parking</title><link rel='stylesheet' href='css/style.css'></head><body>");

            // Navbar
            html.append("<header class='navbar'><div class='container nav-container'>");
            html.append("<a href='dashboard.jsp' class='brand'><div class='brand-icon'>🎫</div><span>ParkSmart <small style='font-size:0.75rem; color:var(--accent-cyan);'>Passes</small></span></a>");
            html.append("<ul class='nav-links'>");
            html.append("<li><a href='dashboard.jsp' class='nav-link'>Dashboard</a></li>");
            html.append("<li><a href='parking-slots.jsp' class='nav-link'>Interactive Lot</a></li>");
            html.append("<li><a href='my-tickets.jsp' class='nav-link active'>My Tickets</a></li>");
            html.append("<li><span style='font-size:0.85rem; color:var(--text-secondary);'>").append(escapeHtml(user.getUsername())).append("</span></li>");
            html.append("<li><a href='logout' class='btn btn-secondary btn-sm' style='color:var(--accent-rose);'>Sign Out 🚪</a></li>");
            html.append("</ul></div></header>");

            html.append("<main class='container' style='padding-top:36px; padding-bottom:60px;'>");

            if ("true".equals(q.get("paid"))) {
                html.append("<div class='alert alert-success'><span>✅</span><div><strong>Payment Settled!</strong> Ticket <strong>")
                    .append(escapeHtml(q.get("ticket"))).append("</strong> closed. Final amount paid: <strong>₹")
                    .append(escapeHtml(q.get("amount"))).append("</strong>. Spot vacated.</div></div>");
            }

            html.append("<div class='section-header'><div><h1 style='font-size:1.8rem; font-weight:700; margin-bottom:6px;'>🎫 Digital Parking Tickets &amp; Invoices</h1><p style='color:var(--text-secondary); font-size:0.95rem;'>Active access passes and billing history for ").append(escapeHtml(user.getUsername())).append("</p></div><a href='parking-slots.jsp' class='btn btn-primary btn-sm'>+ Book Another Spot</a></div>");

            if (tickets.isEmpty()) {
                html.append("<div style='background:var(--bg-card); border:1px dashed var(--border-color); border-radius:var(--radius-lg); padding:50px 20px; text-align:center;'><div style='font-size:3rem; margin-bottom:12px;'>🎟️</div><h3 style='font-size:1.3rem; margin-bottom:8px;'>No Parking Tickets Found</h3><p style='color:var(--text-secondary); margin-bottom:24px; font-size:0.95rem;'>You do not have any active or previous parking reservations yet.</p><a href='parking-slots.jsp' class='btn btn-primary'>Book an Available Spot Now</a></div>");
            } else {
                html.append("<div style='display:flex; flex-direction:column; gap:16px;'>");
                for (ParkingTicket t : tickets) {
                    boolean isActive = "ACTIVE".equals(t.getStatus());
                    html.append("<div class='ticket-card' style='").append(isActive ? "border-color:rgba(6,182,212,0.4); box-shadow:var(--shadow-glow-cyan);" : "").append("'>");
                    html.append("<div><div style='display:flex; align-items:center; gap:12px; margin-bottom:10px;'>");
                    html.append("<span style='font-family:monospace; font-size:1.15rem; font-weight:800; color:var(--accent-cyan);'>").append(escapeHtml(t.getTicketId())).append("</span>");
                    if (isActive) {
                        html.append("<span class='slot-badge vacant'>● ACTIVE PASS</span>");
                    } else {
                        html.append("<span class='slot-badge' style='background:rgba(148,163,184,0.15); color:var(--text-secondary);'>✓ COMPLETED</span>");
                    }
                    html.append("<span class='nav-badge' style='background:rgba(255,255,255,0.05); color:var(--text-primary); border-color:var(--border-color);'>Bay ").append(escapeHtml(t.getSpotId())).append("</span>");
                    html.append("</div>");

                    html.append("<div class='ticket-details'>");
                    html.append("<div><div class='detail-label'>Vehicle Plate</div><div class='detail-value'>").append(escapeHtml(t.getVehicleNumber())).append("</div></div>");
                    html.append("<div><div class='detail-label'>Classification</div><div class='detail-value'>").append(escapeHtml(t.getVehicleType())).append("</div></div>");
                    html.append("<div><div class='detail-label'>Entry Timestamp</div><div class='detail-value'>").append(escapeHtml(t.getFormattedEntryTime())).append("</div></div>");
                    html.append("<div><div class='detail-label'>Exit Timestamp</div><div class='detail-value'>").append(escapeHtml(t.getFormattedExitTime())).append("</div></div>");
                    html.append("<div><div class='detail-label'>").append(isActive ? "Live Duration" : "Total Duration").append("</div><div class='detail-value ").append(isActive ? "live-timer" : "").append("' data-entry='").append(escapeHtml(t.getFormattedEntryTime())).append("' style='color:var(--accent-emerald);'>").append(t.getDurationMinutes()).append(" mins</div></div>");
                    html.append("<div><div class='detail-label'>Rate / Hour</div><div class='detail-value'>₹").append(t.getHourlyRate()).append("</div></div>");
                    html.append("</div></div>");

                    html.append("<div style='text-align:right; min-width:160px;'>");
                    html.append("<div style='font-size:0.8rem; color:var(--text-muted); text-transform:uppercase;'>").append(isActive ? "Current Accrued Fee" : "Final Amount Paid").append("</div>");
                    html.append("<div style='font-size:1.8rem; font-weight:800; color:").append(isActive ? "var(--accent-amber)" : "var(--accent-emerald)").append("; margin-bottom:10px;'>₹").append(t.getTotalAmount()).append("</div>");
                    if (isActive) {
                        html.append("<form action='checkout' method='POST' style='margin:0;'><input type='hidden' name='ticketId' value='").append(escapeHtml(t.getTicketId())).append("'><button type='submit' class='btn btn-primary btn-sm btn-block'>💳 Checkout &amp; Pay</button></form>");
                    } else {
                        html.append("<span style='font-size:0.82rem; color:var(--accent-emerald); font-weight:600;'>✓ PAID &amp; CLOSED</span>");
                    }
                    html.append("</div></div>");
                }
                html.append("</div>");
            }

            html.append("</main><footer><div class='container'><p>Smart Parking Management System • Digital Passes</p></div></footer>");
            html.append("<script src='js/parking.js'></script></body></html>");

            sendHtml(exchange, html.toString());
        }
    }

    /** Booking action */
    static class BookingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { sendMethodNotAllowed(exchange); return; }
            User user = getAuthenticatedUser(exchange);
            if (user == null) {
                sendRedirect(exchange, "/login.html");
                return;
            }

            Map<String, String> form = parseFormData(exchange);
            String spotId = form.get("spotId");
            String vehicleNumber = form.get("vehicleNumber");
            String vehicleType = form.get("vehicleType");

            if (vehicleNumber == null || vehicleNumber.trim().isEmpty()) {
                vehicleNumber = user.getVehicleNumber();
            }
            if (vehicleType == null || vehicleType.trim().isEmpty()) {
                vehicleType = user.getVehicleType();
            }

            try {
                ParkingTicket ticket = parkingService.bookSpot(spotId, user.getUsername(), vehicleNumber, vehicleType);
                sendRedirect(exchange, "/dashboard.jsp?booked=true&spot=" + URLEncoder.encode(spotId, StandardCharsets.UTF_8.toString()) + "&ticket=" + ticket.getTicketId());
            } catch (SlotUnavailableException e) {
                sendRedirect(exchange, "/parking-slots.jsp?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8.toString()));
            } catch (Exception e) {
                sendRedirect(exchange, "/parking-slots.jsp?error=" + URLEncoder.encode("Booking failed: " + e.getMessage(), StandardCharsets.UTF_8.toString()));
            }
        }
    }

    /** Checkout action */
    static class CheckoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { sendMethodNotAllowed(exchange); return; }
            User user = getAuthenticatedUser(exchange);
            if (user == null) {
                sendRedirect(exchange, "/login.html");
                return;
            }

            Map<String, String> form = parseFormData(exchange);
            String ticketId = form.get("ticketId");
            if (ticketId != null && !ticketId.trim().isEmpty()) {
                ParkingTicket ownedTicket = null;
                for (ParkingTicket candidate : parkingService.getTicketsByUsername(user.getUsername())) {
                    if (candidate.getTicketId().equals(ticketId.trim())) { ownedTicket = candidate; break; }
                }
                ParkingTicket ticket = ownedTicket != null && "ACTIVE".equals(ownedTicket.getStatus())
                        ? parkingService.checkoutTicket(ownedTicket.getTicketId()) : null;
                if (ticket != null) {
                    sendRedirect(exchange, "/my-tickets.jsp?paid=true&ticket=" + URLEncoder.encode(ticket.getTicketId(), StandardCharsets.UTF_8.toString()) + "&amount=" + ticket.getTotalAmount());
                    return;
                }
            }
            sendRedirect(exchange, "/my-tickets.jsp");
        }
    }

    /** Phase 3 & 4 JSON API */
    static class SlotApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) { sendMethodNotAllowed(exchange); return; }
            Map<String, String> q = parseQueryParams(exchange);
            String zone = q.get("zone");
            String floorStr = q.get("floor");

            List<ParkingSpot> spots;
            if (floorStr != null && !floorStr.isEmpty()) {
                try {
                    int floor = Integer.parseInt(floorStr);
                    spots = parkingService.getSpotsByFloor(floor);
                } catch (NumberFormatException e) {
                    spots = parkingService.getAllSpots();
                }
            } else if (zone != null && !zone.isEmpty()) {
                spots = parkingService.getSpotsByZone(zone);
            } else {
                spots = parkingService.getAllSpots();
            }

            String json = JsonUtil.spotListToJson(spots);
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}
