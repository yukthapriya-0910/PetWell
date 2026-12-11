package com.petcare.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.petcare.database.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * DashboardServlet - Returns JSON summary data for the dashboard:
 *   totalPets, upcomingAppointments, vaccinationsDue,
 *   recentPets (last 2), recentAppointments (next 2 upcoming).
 */
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.setStatus(401);
            out.write("{\"error\":\"Not authenticated\"}");
            return;
        }

        Integer userId = (Integer) session.getAttribute("user_id");
        if (userId == null) {
            // Demo mode – return zeroed stats
            out.write("{\"totalPets\":0,\"upcomingAppointments\":0,\"vaccinationsDue\":0,"
                    + "\"recentPets\":[],\"recentAppointments\":[]}");
            return;
        }

        int totalPets            = 0;
        int upcomingAppointments = 0;
        int vaccinationsDue      = 0;
        StringBuilder petsJson  = new StringBuilder("[");
        StringBuilder apptJson  = new StringBuilder("[");

        try (Connection con = DBConnection.getConnection()) {

            // 1. Total pets
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM pets WHERE user_id = ?")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) totalPets = rs.getInt(1);
                }
            }

            // 2. Upcoming appointments (date >= today, not Cancelled)
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM appointments WHERE user_id = ? "
                  + "AND appointment_date >= CURDATE() AND status != 'Cancelled'")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) upcomingAppointments = rs.getInt(1);
                }
            }

            // 3. Vaccinations due (health_records with status = 'Due Soon')
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COUNT(*) FROM health_records hr "
                  + "JOIN pets p ON hr.pet_id = p.pet_id "
                  + "WHERE p.user_id = ? AND hr.status = 'Due Soon'")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) vaccinationsDue = rs.getInt(1);
                }
            }

            // 4. Recent pets (last 2 added)
            boolean first = true;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT pet_id, name, species, breed, age, gender, status "
                  + "FROM pets WHERE user_id = ? ORDER BY created_at DESC LIMIT 2")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (!first) petsJson.append(",");
                        first = false;
                        String sp = rs.getString("species");
                        String icon = "Dog".equalsIgnoreCase(sp) ? "\uD83D\uDC15"
                                    : "Cat".equalsIgnoreCase(sp) ? "\uD83D\uDC08" : "\uD83D\uDC3E";
                        petsJson.append("{");
                        petsJson.append("\"id\":").append(rs.getInt("pet_id")).append(",");
                        petsJson.append("\"icon\":\"").append(icon).append("\",");
                        petsJson.append("\"name\":\"").append(escape(rs.getString("name"))).append("\",");
                        petsJson.append("\"species\":\"").append(escape(sp)).append("\",");
                        petsJson.append("\"breed\":\"").append(escape(rs.getString("breed"))).append("\",");
                        petsJson.append("\"age\":\"").append(escape(rs.getString("age"))).append("\",");
                        petsJson.append("\"gender\":\"").append(escape(rs.getString("gender"))).append("\",");
                        petsJson.append("\"status\":\"").append(escape(rs.getString("status"))).append("\"");
                        petsJson.append("}");
                    }
                }
            }

            // 5. Recent upcoming appointments (next 2)
            first = true;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT a.appointment_id, p.name AS pet_name, p.species, "
                  + "a.service_name, a.doctor_name, a.appointment_date, a.time_slot, a.status "
                  + "FROM appointments a JOIN pets p ON a.pet_id = p.pet_id "
                  + "WHERE a.user_id = ? AND a.appointment_date >= CURDATE() AND a.status != 'Cancelled' "
                  + "ORDER BY a.appointment_date ASC LIMIT 2")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (!first) apptJson.append(",");
                        first = false;
                        String sp = rs.getString("species");
                        String icon = "Dog".equalsIgnoreCase(sp) ? "\uD83D\uDC15"
                                    : "Cat".equalsIgnoreCase(sp) ? "\uD83D\uDC08" : "\uD83D\uDC3E";
                        apptJson.append("{");
                        apptJson.append("\"id\":").append(rs.getInt("appointment_id")).append(",");
                        apptJson.append("\"pet\":\"").append(icon).append(" ").append(escape(rs.getString("pet_name"))).append("\",");
                        apptJson.append("\"service\":\"").append(escape(rs.getString("service_name"))).append("\",");
                        apptJson.append("\"doctor\":\"").append(escape(rs.getString("doctor_name"))).append("\",");
                        apptJson.append("\"date\":\"").append(escape(rs.getString("appointment_date"))).append("\",");
                        apptJson.append("\"time\":\"").append(escape(rs.getString("time_slot"))).append("\",");
                        apptJson.append("\"status\":\"").append(escape(rs.getString("status"))).append("\"");
                        apptJson.append("}");
                    }
                }
            }

        } catch (Exception e) {
            getServletContext().log("DashboardServlet error: " + e.getMessage());
        }

        petsJson.append("]");
        apptJson.append("]");

        out.write("{");
        out.write("\"totalPets\":" + totalPets + ",");
        out.write("\"upcomingAppointments\":" + upcomingAppointments + ",");
        out.write("\"vaccinationsDue\":" + vaccinationsDue + ",");
        out.write("\"recentPets\":" + petsJson + ",");
        out.write("\"recentAppointments\":" + apptJson);
        out.write("}");
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
