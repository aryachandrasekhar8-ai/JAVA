package com.smartparking.servlet;

import com.smartparking.exception.SlotUnavailableException;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.User;
import com.smartparking.service.ParkingService;
import com.smartparking.service.ParkingServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Phase 4: Server-Side Integration
 * Handles smart parking spot booking and ticket issuance.
 * Protected: requires an active user session.
 */
@WebServlet(name = "BookingServlet", urlPatterns = {"/book-slot", "/BookingServlet"})
public class BookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ParkingService parkingService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.parkingService = ParkingServiceImpl.getInstance();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html?error=" 
                    + URLEncoder.encode("Please log in to book a parking spot.", StandardCharsets.UTF_8.toString()));
            return;
        }

        User user = (User) session.getAttribute("user");
        String spotId = request.getParameter("spotId");
        String vehicleNumber = request.getParameter("vehicleNumber");
        String vehicleType = request.getParameter("vehicleType");

        if (vehicleNumber == null || vehicleNumber.trim().isEmpty()) {
            vehicleNumber = user.getVehicleNumber();
        }
        if (vehicleType == null || vehicleType.trim().isEmpty()) {
            vehicleType = user.getVehicleType();
        }

        try {
            ParkingTicket ticket = parkingService.bookSpot(spotId, user.getUsername(), vehicleNumber, vehicleType);
            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?booked=true&spot=" 
                    + URLEncoder.encode(spotId, StandardCharsets.UTF_8.toString()) 
                    + "&ticket=" + ticket.getTicketId());
        } catch (SlotUnavailableException e) {
            response.sendRedirect(request.getContextPath() + "/parking-slots.jsp?error=" 
                    + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8.toString()));
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/parking-slots.jsp?error=" 
                    + URLEncoder.encode("Booking failed: " + e.getMessage(), StandardCharsets.UTF_8.toString()));
        }
    }
}
