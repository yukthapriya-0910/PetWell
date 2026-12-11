package com.petcare.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents a pet profile stored in the `pets` table.
 */
public class Pet {

    private int petId;
    private int userId;
    private String name;
    private String species;
    private String breed;
    private String age;
    private String gender;          // 'Male', 'Female', 'Unknown'
    private BigDecimal weightKg;
    private String microchipNo;
    private String specialNotes;
    private String status;          // e.g. 'Healthy', 'Under Treatment'
    private Timestamp createdAt;

    // ── Constructors ──────────────────────────────────────────────────

    public Pet() {}

    public Pet(int userId, String name, String species, String breed,
               String age, String gender, BigDecimal weightKg,
               String microchipNo, String specialNotes) {
        this.userId      = userId;
        this.name        = name;
        this.species     = species;
        this.breed       = breed;
        this.age         = age;
        this.gender      = gender;
        this.weightKg    = weightKg;
        this.microchipNo = microchipNo;
        this.specialNotes = specialNotes;
        this.status      = "Healthy";
    }

    // ── Getters & Setters ──────────────────────────────────────────────

    public int getPetId()                      { return petId; }
    public void setPetId(int petId)            { this.petId = petId; }

    public int getUserId()                     { return userId; }
    public void setUserId(int userId)          { this.userId = userId; }

    public String getName()                    { return name; }
    public void setName(String name)           { this.name = name; }

    public String getSpecies()                 { return species; }
    public void setSpecies(String species)     { this.species = species; }

    public String getBreed()                   { return breed; }
    public void setBreed(String breed)         { this.breed = breed; }

    public String getAge()                     { return age; }
    public void setAge(String age)             { this.age = age; }

    public String getGender()                  { return gender; }
    public void setGender(String gender)       { this.gender = gender; }

    public BigDecimal getWeightKg()            { return weightKg; }
    public void setWeightKg(BigDecimal w)      { this.weightKg = w; }

    public String getMicrochipNo()             { return microchipNo; }
    public void setMicrochipNo(String m)       { this.microchipNo = m; }

    public String getSpecialNotes()            { return specialNotes; }
    public void setSpecialNotes(String n)      { this.specialNotes = n; }

    public String getStatus()                  { return status; }
    public void setStatus(String status)       { this.status = status; }

    public Timestamp getCreatedAt()            { return createdAt; }
    public void setCreatedAt(Timestamp t)      { this.createdAt = t; }

    /**
     * Returns an emoji icon based on species for frontend rendering.
     */
    public String getIcon() {
        if (species == null) return "🐾";
        switch (species.toLowerCase()) {
            case "dog":    return "🐕";
            case "cat":    return "🐈";
            case "rabbit": return "🐰";
            case "bird":   return "🦜";
            default:       return "🐾";
        }
    }

    @Override
    public String toString() {
        return "Pet{petId=" + petId + ", name='" + name + "', species='" + species + "'}";
    }
}
