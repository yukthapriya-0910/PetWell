package com.petcare.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Represents an appointment record stored in the `appointments` table.
 */
public class Appointment {

    private int appointmentId;
    private int userId;
    private int petId;
    private String petName;         // joined from pets table
    private String petSpecies;      // joined from pets table
    private String serviceName;
    private String doctorName;
    private Date appointmentDate;
    private String timeSlot;
    private String status;          // 'Pending', 'Confirmed', 'Completed', 'Cancelled'
    private String notes;
    private Timestamp createdAt;

    // ── Constructors ──────────────────────────────────────────────────

    public Appointment() {}

    public Appointment(int userId, int petId, String serviceName, String doctorName,
                       Date appointmentDate, String timeSlot, String notes) {
        this.userId          = userId;
        this.petId           = petId;
        this.serviceName     = serviceName;
        this.doctorName      = doctorName;
        this.appointmentDate = appointmentDate;
        this.timeSlot        = timeSlot;
        this.status          = "Confirmed";
        this.notes           = notes;
    }

    // ── Getters & Setters ──────────────────────────────────────────────

    public int getAppointmentId()               { return appointmentId; }
    public void setAppointmentId(int id)        { this.appointmentId = id; }

    public int getUserId()                      { return userId; }
    public void setUserId(int userId)           { this.userId = userId; }

    public int getPetId()                       { return petId; }
    public void setPetId(int petId)             { this.petId = petId; }

    public String getPetName()                  { return petName; }
    public void setPetName(String petName)      { this.petName = petName; }

    public String getPetSpecies()               { return petSpecies; }
    public void setPetSpecies(String s)         { this.petSpecies = s; }

    public String getServiceName()              { return serviceName; }
    public void setServiceName(String s)        { this.serviceName = s; }

    public String getDoctorName()               { return doctorName; }
    public void setDoctorName(String d)         { this.doctorName = d; }

    public Date getAppointmentDate()            { return appointmentDate; }
    public void setAppointmentDate(Date d)      { this.appointmentDate = d; }

    public String getTimeSlot()                 { return timeSlot; }
    public void setTimeSlot(String t)           { this.timeSlot = t; }

    public String getStatus()                   { return status; }
    public void setStatus(String status)        { this.status = status; }

    public String getNotes()                    { return notes; }
    public void setNotes(String notes)          { this.notes = notes; }

    public Timestamp getCreatedAt()             { return createdAt; }
    public void setCreatedAt(Timestamp t)       { this.createdAt = t; }

    /**
     * Returns an emoji icon for the pet species.
     */
    public String getPetIcon() {
        if (petSpecies == null) return "🐾";
        switch (petSpecies.toLowerCase()) {
            case "dog":    return "🐕";
            case "cat":    return "🐈";
            case "rabbit": return "🐰";
            case "bird":   return "🦜";
            default:       return "🐾";
        }
    }

    @Override
    public String toString() {
        return "Appointment{id=" + appointmentId + ", pet='" + petName + "', service='" + serviceName + "'}";
    }
}
