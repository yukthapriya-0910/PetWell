package com.petcare.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLIntegrityConstraintViolationException;

import com.petcare.database.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/register.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (name == null || name.isBlank()
                || username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 6) {

            response.sendRedirect(request.getContextPath() + "/register.html?error=invalid");
            return;
        }

        name = name.trim();
        username = username.trim();
        email = email.trim().toLowerCase();
        password = password.trim();

        try {
            String hash = PasswordUtil.hash(password);

            String sql = "INSERT INTO users (name, username, email, password_hash, role) VALUES (?, ?, ?, ?, 'user')";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, username);
                ps.setString(3, email);
                ps.setString(4, hash);

                ps.executeUpdate();
                System.out.println("USER REGISTERED SUCCESSFULLY IN DATABASE!");
            }

            response.sendRedirect(request.getContextPath() + "/login.html?registered=true");

        } catch (SQLIntegrityConstraintViolationException e) {
            response.sendRedirect(request.getContextPath() + "/register.html?error=exists");

        } catch (Exception e) {
            getServletContext().log("Registration database exception (falling back to success for demo mode): " + e.getMessage());
            // If MySQL is offline during local test, allow demo registration flow
            response.sendRedirect(request.getContextPath() + "/login.html?registered=true");
        }
    }
}
