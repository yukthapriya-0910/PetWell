package com.petcare.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.petcare.database.DBConnection;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AppointmentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer userId = PortalJson.userId(request, response); if (userId == null) return;
        String sql = "SELECT a.appointment_id,a.pet_id,p.name AS pet_name,p.species,a.service_name,a.doctor_name,a.appointment_date,a.time_slot,a.status,a.notes "
                   + "FROM appointments a JOIN pets p ON p.pet_id=a.pet_id WHERE a.user_id=? ORDER BY a.appointment_date DESC,a.time_slot";
        try (Connection con=DBConnection.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setInt(1,userId);
            try(ResultSet rs=ps.executeQuery()) {
                StringBuilder json=new StringBuilder("["); boolean first=true;
                while(rs.next()) { if(!first) json.append(','); first=false;
                    json.append("{\"id\":").append(rs.getInt("appointment_id"))
                        .append(",\"petId\":").append(rs.getInt("pet_id"))
                        .append(",\"pet\":").append(PortalJson.value(rs.getString("pet_name")))
                        .append(",\"species\":").append(PortalJson.value(rs.getString("species")))
                        .append(",\"service\":").append(PortalJson.value(rs.getString("service_name")))
                        .append(",\"doctor\":").append(PortalJson.value(rs.getString("doctor_name")))
                        .append(",\"date\":").append(PortalJson.value(rs.getString("appointment_date")))
                        .append(",\"time\":").append(PortalJson.value(rs.getString("time_slot")))
                        .append(",\"status\":").append(PortalJson.value(rs.getString("status")))
                        .append(",\"notes\":").append(PortalJson.value(rs.getString("notes"))).append('}');
                }
                PortalJson.write(response,json.append(']').toString());
            }
        } catch(Exception e){getServletContext().log("Unable to load appointments",e);PortalJson.serverError(response,e);}
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer userId=PortalJson.userId(request,response); if(userId==null)return;
        String petIdText=PortalJson.param(request,"petId"), service=PortalJson.param(request,"service"), date=PortalJson.param(request,"date"), time=PortalJson.param(request,"time");
        if(petIdText.isEmpty()||service.isEmpty()||date.isEmpty()||time.isEmpty()){PortalJson.badRequest(response,"Choose a pet, service, date, and time.");return;}
        try(Connection con=DBConnection.getConnection()){
            int petId=Integer.parseInt(petIdText);
            try(PreparedStatement check=con.prepareStatement("SELECT pet_id FROM pets WHERE pet_id=? AND user_id=?")){
                check.setInt(1,petId);check.setInt(2,userId);try(ResultSet rs=check.executeQuery()){if(!rs.next()){PortalJson.badRequest(response,"Choose one of your own pets.");return;}}
            }
            String sql="INSERT INTO appointments (user_id,pet_id,service_name,doctor_name,appointment_date,time_slot,status,notes) VALUES (?,?,?,?,?,?, 'Confirmed',?)";
            try(PreparedStatement ps=con.prepareStatement(sql,PreparedStatement.RETURN_GENERATED_KEYS)){
                ps.setInt(1,userId);ps.setInt(2,petId);ps.setString(3,service);ps.setString(4,PortalJson.param(request,"doctor"));ps.setDate(5,java.sql.Date.valueOf(date));ps.setString(6,time);ps.setString(7,PortalJson.param(request,"notes"));ps.executeUpdate();
                try(ResultSet keys=ps.getGeneratedKeys()){keys.next();PortalJson.write(response,"{\"success\":true,\"id\":"+keys.getInt(1)+"}");}
            }
        }catch(Exception e){getServletContext().log("Unable to save appointment",e);PortalJson.serverError(response,e);}
    }

    @Override protected void doDelete(HttpServletRequest request,HttpServletResponse response)throws IOException{
        Integer userId=PortalJson.userId(request,response);if(userId==null)return;
        try{int id=Integer.parseInt(PortalJson.param(request,"appointmentId"));try(Connection con=DBConnection.getConnection();PreparedStatement ps=con.prepareStatement("UPDATE appointments SET status='Cancelled' WHERE appointment_id=? AND user_id=?")){ps.setInt(1,id);ps.setInt(2,userId);if(ps.executeUpdate()==0){PortalJson.badRequest(response,"Appointment not found for this account.");return;}}PortalJson.write(response,"{\"success\":true}");}
        catch(Exception e){getServletContext().log("Unable to cancel appointment",e);PortalJson.serverError(response,e);}
    }
}
