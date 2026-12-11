package com.petcare.model;

import java.sql.Timestamp;

/**
 * Represents a user account stored in the `users` table.
 * Field names match the database columns: user_id, name, username,
 * email, password_hash, role, created_at.
 */
public class User {

    private int userId;
    private String name;
    private String username;    // unique login handle (DB: username)
    private String email;
    private String password;    // plain password for validation; stored as hash in DB
    private String role;        // 'user' or 'admin'
    private Timestamp createdAt;

    // ── Constructors ──────────────────────────────────────────────────

    /** Default no-arg constructor. */
    public User() {}

    /**
     * Minimal constructor used during registration.
     */
    public User(String name, String username, String email, String password) {
        this.name     = name;
        this.username = username;
        this.email    = email;
        this.password = password;
        this.role     = "user";
    }

    /**
     * Full constructor including DB-assigned fields.
     */
    public User(int userId, String name, String username, String email,
                String password, String role) {
        this.userId   = userId;
        this.name     = name;
        this.username = username;
        this.email    = email;
        this.password = password;
        this.role     = role;
    }

    // ── Getters & Setters ──────────────────────────────────────────────

    public int getUserId()                     { return userId; }
    public void setUserId(int userId)          { this.userId = userId; }

    public String getName()                    { return name; }
    public void setName(String name)           { this.name = name; }

    public String getUsername()                { return username; }
    public void setUsername(String username)   { this.username = username; }

    public String getEmail()                   { return email; }
    public void setEmail(String email)         { this.email = email; }

    public String getPassword()                { return password; }
    public void setPassword(String password)   { this.password = password; }

    public String getRole()                    { return role; }
    public void setRole(String role)           { this.role = role; }

    public Timestamp getCreatedAt()            { return createdAt; }
    public void setCreatedAt(Timestamp t)      { this.createdAt = t; }

    // ── Validation Helpers ────────────────────────────────────────────

    /** Name must be non-blank. */
    public boolean isValidName() {
        return name != null && !name.trim().isEmpty();
    }

    /**
     * Username must be non-blank and 3–50 characters,
     * containing only letters, digits, underscores, or hyphens.
     */
    public boolean isValidUsername() {
        if (username == null || username.trim().isEmpty()) return false;
        return username.trim().matches("[a-zA-Z0-9_\\-]{3,50}");
    }

    /** Email must contain '@' and a '.' after it. */
    public boolean isValidEmail() {
        if (email == null || email.trim().isEmpty()) return false;
        int at = email.indexOf('@');
        return at > 0 && email.indexOf('.', at) > at + 1;
    }

    /** Password must be at least 6 characters. */
    public boolean isValidPassword() {
        return password != null && password.length() >= 6;
    }

    /** Returns true if this is an admin account. */
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", username='" + username + "', role='" + role + "'}";
    }
}