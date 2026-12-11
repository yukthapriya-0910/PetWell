package com.petcare.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.petcare.database.DBConnection;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class PetServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer userId = PortalJson.userId(request, response);
        if (userId == null) return;
        String sql = "SELECT pet_id,name,species,breed,age,gender,weight_kg,special_notes,status FROM pets WHERE user_id=? ORDER BY created_at DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder json = new StringBuilder("[" );
                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(',');
                    first = false;
                    json.append("{\"id\":").append(rs.getInt("pet_id"))
                        .append(",\"name\":").append(PortalJson.value(rs.getString("name")))
                        .append(",\"species\":").append(PortalJson.value(rs.getString("species")))
                        .append(",\"breed\":").append(PortalJson.value(rs.getString("breed")))
                        .append(",\"age\":").append(PortalJson.value(rs.getString("age")))
                        .append(",\"gender\":").append(PortalJson.value(rs.getString("gender")))
                        .append(",\"weight\":").append(PortalJson.value(rs.getString("weight_kg")))
                        .append(",\"notes\":").append(PortalJson.value(rs.getString("special_notes")))
                        .append(",\"status\":").append(PortalJson.value(rs.getString("status"))).append('}');
                }
                json.append(']');
                PortalJson.write(response, json.toString());
            }
        } catch (Exception e) { getServletContext().log("Unable to load pets", e); PortalJson.serverError(response, e); }
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer userId = PortalJson.userId(request, response);
        if (userId == null) return;
        String name = PortalJson.param(request, "name"), species = PortalJson.param(request, "species");
        if (name.isEmpty() || species.isEmpty()) { PortalJson.badRequest(response, "Enter a pet name and species."); return; }
        String sql = "INSERT INTO pets (user_id,name,species,breed,age,gender,weight_kg,special_notes,status) VALUES (?,?,?,?,?,?,?,?, 'Healthy')";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId); ps.setString(2, name); ps.setString(3, species);
            ps.setString(4, PortalJson.param(request, "breed")); ps.setString(5, PortalJson.param(request, "age"));
            String gender = PortalJson.param(request, "gender");
            ps.setString(6, gender.isEmpty() ? "Unknown" : gender);
            String weight = PortalJson.param(request, "weight");
            if (weight.isEmpty()) ps.setNull(7, java.sql.Types.DECIMAL); else ps.setBigDecimal(7, new java.math.BigDecimal(weight));
            ps.setString(8, PortalJson.param(request, "notes"));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); PortalJson.write(response, "{\"success\":true,\"id\":" + keys.getInt(1) + "}"); }
        } catch (Exception e) { getServletContext().log("Unable to save pet", e); PortalJson.serverError(response, e); }
    }

    @Override protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer userId = PortalJson.userId(request, response);
        if (userId == null) return;
        try {
            int petId = Integer.parseInt(PortalJson.param(request, "petId"));
            try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM pets WHERE pet_id=? AND user_id=?")) {
                ps.setInt(1, petId); ps.setInt(2, userId);
                if (ps.executeUpdate() == 0) { PortalJson.badRequest(response, "Pet not found for this account."); return; }
            }
            PortalJson.write(response, "{\"success\":true}");
        } catch (Exception e) { getServletContext().log("Unable to delete pet", e); PortalJson.serverError(response, e); }
    }
}
