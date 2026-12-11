package com.petcare.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.petcare.database.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Directing GET /login requests directly to login.html
        response.sendRedirect(request.getContextPath() + "/login.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/login.html?error=empty");
            return;
        }

        username = username.trim();
        password = password.trim();

        // 1. Try MySQL Database authentication first
        boolean authenticated = false;
        String userName = null;
        String userRole = "user";
        Integer userId = null;

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT user_id, name, password_hash, role FROM users WHERE username = ? OR email = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, username);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String storedHash = rs.getString("password_hash");
                        boolean passMatches = false;

                        try {
                            passMatches = PasswordUtil.verify(password, storedHash)
                                    || password.equals(storedHash);
                        } catch (Exception ex) {
                            passMatches = password.equals(storedHash);
                        }

                        if (passMatches) {
                            authenticated = true;
                            userId = rs.getInt("user_id");
                            userName = rs.getString("name");
                            String role = rs.getString("role");
                            if (role != null && !role.isBlank()) {
                                userRole = role;
                            }
                        }
                    }
                }
            }
        } catch (Exception dbEx) {
            getServletContext().log("Database login query note (trying demo fallback): " + dbEx.getMessage());
        }

        // 2. Demo fallback if MySQL is offline or demo accounts are tested
        if (!authenticated) {
            if (("ananya123".equalsIgnoreCase(username) || "ananya@gmail.com".equalsIgnoreCase(username))
                    && "Ananya@123".equals(password)) {
                authenticated = true;
                userName = "Ananya";
                userRole = "user";
                userId = 1;
            } else if (("rahul123".equalsIgnoreCase(username) || "rahul@gmail.com".equalsIgnoreCase(username))
                    && "Rahul@123".equals(password)) {
                authenticated = true;
                userName = "Rahul";
                userRole = "user";
                userId = 2;
            } else if ("admin".equalsIgnoreCase(username) && "admin123".equals(password)) {
                authenticated = true;
                userName = "System Administrator";
                userRole = "admin";
                userId = 3;
            }
        }

        if (authenticated) {
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("user", (userName != null) ? userName : username);
            session.setAttribute("username", username);
            session.setAttribute("role", userRole);
            if (userId != null) {
                session.setAttribute("user_id", userId);
            }

            if ("admin".equalsIgnoreCase(userRole)) {
                response.sendRedirect(request.getContextPath() + "/admin.html");
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
            }
            return;
        }

        // Invalid credentials - return to login with error parameter
        response.sendRedirect(request.getContextPath() + "/login.html?error=invalid");
    }
}
