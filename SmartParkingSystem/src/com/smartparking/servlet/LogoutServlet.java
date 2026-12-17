package com.smartparking.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Phase 4: Server-Side Integration and Execution
 * Handles logout and session invalidation.
 * Explicitly terminates user session and clears all session-bound attributes.
 */
@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout", "/LogoutServlet"})
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processLogout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        processLogout(request, response);
    }

    private void processLogout(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        // Phase 4: Invalidate existing session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("user");
            session.removeAttribute("username");
            session.removeAttribute("role");
            session.invalidate(); // Destroys session on the server
        }

        // Prevent client-side caching of protected content
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Redirect to login page with logout confirmation flag
        response.sendRedirect(request.getContextPath() + "/login.html?loggedOut=true");
    }
}
