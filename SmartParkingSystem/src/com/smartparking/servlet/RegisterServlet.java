package com.smartparking.servlet;

import com.smartparking.exception.InvalidInputException;
import com.smartparking.model.User;
import com.smartparking.service.UserService;
import com.smartparking.service.UserServiceImpl;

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
 * Phase 4: Server-Side Integration and Execution
 * Processes user registration using Servlet POST request.
 * Performs rigorous server-side validation and persists new user.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register", "/RegisterServlet"})
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserService userService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.userService = UserServiceImpl.getInstance();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/register.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phoneNumber = request.getParameter("phoneNumber");
        String vehicleNumber = request.getParameter("vehicleNumber");
        String vehicleType = request.getParameter("vehicleType");

        User newUser = new User(
                username, password, fullName, email,
                phoneNumber, vehicleNumber, vehicleType, "DRIVER"
        );

        try {
            // Process registration and validate
            userService.register(newUser);

            // Auto-login newly registered user via session
            HttpSession session = request.getSession(true);
            session.setAttribute("user", newUser);
            session.setAttribute("username", newUser.getUsername());
            session.setAttribute("fullName", newUser.getFullName());
            session.setAttribute("role", newUser.getRole());
            session.setAttribute("vehicleNumber", newUser.getVehicleNumber());
            session.setAttribute("vehicleType", newUser.getVehicleType());

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp?welcome=true");

        } catch (InvalidInputException e) {
            String errorMsg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8.toString());
            response.sendRedirect(request.getContextPath() + "/register.html?error=" + errorMsg);
        } catch (Exception e) {
            String errorMsg = URLEncoder.encode("Registration failed: " + e.getMessage(), StandardCharsets.UTF_8.toString());
            response.sendRedirect(request.getContextPath() + "/register.html?error=" + errorMsg);
        }
    }
}
