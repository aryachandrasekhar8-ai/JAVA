package com.smartparking.servlet;

import com.smartparking.exception.AuthenticationException;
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
 * Processes user login via GET and POST methods.
 * Implements server-side credential validation and session tracking using HttpSession.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login", "/LoginServlet"})
public class LoginServlet extends HttpServlet {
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
        // Check if user is already logged in
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
            return;
        }
        // Otherwise forward to login page
        response.sendRedirect(request.getContextPath() + "/login.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            // Validate credentials on server side (Phase 2 & Phase 4)
            User user = userService.authenticate(username, password);

            // Phase 4: Implement session tracking using HttpSession
            HttpSession previousSession = request.getSession(false);
            if (previousSession != null) {
                previousSession.invalidate();
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("username", user.getUsername());
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("role", user.getRole());
            session.setAttribute("vehicleNumber", user.getVehicleNumber());
            session.setAttribute("vehicleType", user.getVehicleType());
            
            // Session timeout set to 30 minutes
            session.setMaxInactiveInterval(30 * 60);

            // Redirect to authenticated user dashboard
            response.sendRedirect(request.getContextPath() + "/dashboard.jsp");

        } catch (AuthenticationException e) {
            // Forward back to login with descriptive error message
            String errorMsg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8.toString());
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
        } catch (Exception e) {
            String errorMsg = URLEncoder.encode("Unable to sign in right now. Please try again.", StandardCharsets.UTF_8.toString());
            response.sendRedirect(request.getContextPath() + "/login.html?error=" + errorMsg);
        }
    }
}
