package com.smartparking.servlet;

import com.smartparking.model.ParkingSpot;
import com.smartparking.service.ParkingService;
import com.smartparking.service.ParkingServiceImpl;
import com.smartparking.util.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Phase 3 & 4: JSON API Endpoint
 * Serves live parking spot availability in JSON format for dynamic client-side rendering.
 */
@WebServlet(name = "SlotApiServlet", urlPatterns = {"/api/slots", "/SlotApiServlet"})
public class SlotApiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private ParkingService parkingService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.parkingService = ParkingServiceImpl.getInstance();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");

        String zone = request.getParameter("zone");
        String floorStr = request.getParameter("floor");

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

        String jsonResponse = JsonUtil.spotListToJson(spots);
        PrintWriter out = response.getWriter();
        out.print(jsonResponse);
        out.flush();
    }
}
