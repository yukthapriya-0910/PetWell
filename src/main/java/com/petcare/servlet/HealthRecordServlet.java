package com.petcare.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.petcare.database.DBConnection;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class HealthRecordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response)throws IOException{
        Integer userId=PortalJson.userId(request,response);if(userId==null)return;
        String sql="SELECT h.record_id,h.pet_id,p.name AS pet_name,p.species,h.treatment_name,h.category,h.administered_date,h.next_due_date,h.batch_number,h.vet_notes,h.status FROM health_records h JOIN pets p ON p.pet_id=h.pet_id WHERE p.user_id=? ORDER BY h.administered_date DESC";
        try(Connection con=DBConnection.getConnection();PreparedStatement ps=con.prepareStatement(sql)){ps.setInt(1,userId);try(ResultSet rs=ps.executeQuery()){StringBuilder json=new StringBuilder("[");boolean first=true;while(rs.next()){if(!first)json.append(',');first=false;json.append("{\"id\":").append(rs.getInt("record_id")).append(",\"petId\":").append(rs.getInt("pet_id")).append(",\"pet\":").append(PortalJson.value(rs.getString("pet_name"))).append(",\"species\":").append(PortalJson.value(rs.getString("species"))).append(",\"treatment\":").append(PortalJson.value(rs.getString("treatment_name"))).append(",\"category\":").append(PortalJson.value(rs.getString("category"))).append(",\"administered\":").append(PortalJson.value(rs.getString("administered_date"))).append(",\"nextDue\":").append(PortalJson.value(rs.getString("next_due_date"))).append(",\"batch\":").append(PortalJson.value(rs.getString("batch_number"))).append(",\"notes\":").append(PortalJson.value(rs.getString("vet_notes"))).append(",\"status\":").append(PortalJson.value(rs.getString("status"))).append('}');}PortalJson.write(response,json.append(']').toString());}}
        catch(Exception e){getServletContext().log("Unable to load health records",e);PortalJson.serverError(response,e);}
    }

    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response)throws IOException{
        Integer userId=PortalJson.userId(request,response);if(userId==null)return;
        String petText=PortalJson.param(request,"petId"),treatment=PortalJson.param(request,"treatment"),category=PortalJson.param(request,"category"),date=PortalJson.param(request,"date");
        if(petText.isEmpty()||treatment.isEmpty()||category.isEmpty()||date.isEmpty()){PortalJson.badRequest(response,"Choose a pet and fill in treatment, category, and date.");return;}
        try(Connection con=DBConnection.getConnection()){
            int petId=Integer.parseInt(petText);try(PreparedStatement check=con.prepareStatement("SELECT pet_id FROM pets WHERE pet_id=? AND user_id=?")){check.setInt(1,petId);check.setInt(2,userId);try(ResultSet rs=check.executeQuery()){if(!rs.next()){PortalJson.badRequest(response,"Choose one of your own pets.");return;}}}
            String sql="INSERT INTO health_records (pet_id,treatment_name,category,administered_date,next_due_date,batch_number,vet_notes,status) VALUES (?,?,?,?,?,?,?,'Recorded')";
            try(PreparedStatement ps=con.prepareStatement(sql)){ps.setInt(1,petId);ps.setString(2,treatment);ps.setString(3,category);ps.setDate(4,java.sql.Date.valueOf(date));String due=PortalJson.param(request,"nextDue");if(due.isEmpty())ps.setNull(5,java.sql.Types.DATE);else ps.setDate(5,java.sql.Date.valueOf(due));ps.setString(6,PortalJson.param(request,"batch"));ps.setString(7,PortalJson.param(request,"notes"));ps.executeUpdate();}
            PortalJson.write(response,"{\"success\":true}");
        }catch(Exception e){getServletContext().log("Unable to save health record",e);PortalJson.serverError(response,e);}
    }
}
