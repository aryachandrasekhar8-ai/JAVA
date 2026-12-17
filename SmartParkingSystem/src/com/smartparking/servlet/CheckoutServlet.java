package com.smartparking.servlet;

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

/**
 * Phase 4: Server-Side Checkout & Payment Simulation
 * Calculates parking duration and final fee, releases the spot, and marks ticket paid.
 */
@WebServlet(name = "CheckoutServlet", urlPatterns = {"/checkout", "/CheckoutServlet"})
public class CheckoutServlet extends HttpServlet {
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
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        User user = (User) session.getAttribute("user");

        String ticketId = request.getParameter("ticketId");
        if (ticketId != null && !ticketId.trim().isEmpty()) {
            ParkingTicket ownedTicket = null;
            for (ParkingTicket candidate : parkingService.getTicketsByUsername(user.getUsername())) {
                if (candidate.getTicketId().equals(ticketId.trim())) { ownedTicket = candidate; break; }
            }
            ParkingTicket ticket = ownedTicket != null && "ACTIVE".equals(ownedTicket.getStatus())
                    ? parkingService.checkoutTicket(ownedTicket.getTicketId()) : null;
            if (ticket != null) {
                response.sendRedirect(request.getContextPath() + "/my-tickets.jsp?paid=true&ticket=" + ticketId 
                        + "&amount=" + ticket.getTotalAmount());
                return;
            }
        }
        response.sendRedirect(request.getContextPath() + "/my-tickets.jsp");
    }
}
