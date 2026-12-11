package com.petcare.model;

import java.sql.Date;

/**
 * Represents a health/vaccination record stored in the `health_records` table.
 */
public class HealthRecord {

    private int recordId;
    private int petId;
    private String petName;         // joined from pets table
    private String petSpecies;      // joined from pets table
    private String treatmentName;
    private String category;        // e.g. 'Vaccine', 'Deworming', 'Medication'
    private Date administeredDate;
    private Date nextDueDate;
    private String batchNumber;
    private String vetNotes;
    private String status;          // 'Up to date', 'Due Soon', 'Overdue'

    // ── Constructors ──────────────────────────────────────────────────

    public HealthRecord() {}

    public HealthRecord(int petId, String treatmentName, String category,
                        Date administeredDate, Date nextDueDate,
                        String batchNumber, String vetNotes) {
        this.petId           = petId;
        this.treatmentName   = treatmentName;
        this.category        = category;
        this.administeredDate = administeredDate;
        this.nextDueDate     = nextDueDate;
        this.batchNumber     = batchNumber;
        this.vetNotes        = vetNotes;
        this.status          = "Up to date";
    }

    // ── Getters & Setters ──────────────────────────────────────────────

    public int getRecordId()                        { return recordId; }
    public void setRecordId(int id)                 { this.recordId = id; }

    public int getPetId()                           { return petId; }
    public void setPetId(int petId)                 { this.petId = petId; }

    public String getPetName()                      { return petName; }
    public void setPetName(String petName)          { this.petName = petName; }

    public String getPetSpecies()                   { return petSpecies; }
    public void setPetSpecies(String s)             { this.petSpecies = s; }

    public String getTreatmentName()                { return treatmentName; }
    public void setTreatmentName(String t)          { this.treatmentName = t; }

    public String getCategory()                     { return category; }
    public void setCategory(String category)        { this.category = category; }

    public Date getAdministeredDate()               { return administeredDate; }
    public void setAdministeredDate(Date d)         { this.administeredDate = d; }

    public Date getNextDueDate()                    { return nextDueDate; }
    public void setNextDueDate(Date d)              { this.nextDueDate = d; }

    public String getBatchNumber()                  { return batchNumber; }
    public void setBatchNumber(String b)            { this.batchNumber = b; }

    public String getVetNotes()                     { return vetNotes; }
    public void setVetNotes(String n)               { this.vetNotes = n; }

    public String getStatus()                       { return status; }
    public void setStatus(String status)            { this.status = status; }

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

    /**
     * Returns CSS badge class based on status for JSP templates.
     */
    public String getStatusBadgeClass() {
        if (status == null) return "badge-green";
        switch (status.toLowerCase()) {
            case "due soon": return "badge-orange";
            case "overdue":  return "badge-red";
            default:         return "badge-green";
        }
    }

    @Override
    public String toString() {
        return "HealthRecord{id=" + recordId + ", pet='" + petName
                + "', treatment='" + treatmentName + "', status='" + status + "'}";
    }
}
