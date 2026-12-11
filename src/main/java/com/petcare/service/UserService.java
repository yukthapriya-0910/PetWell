package com.petcare.service;

import com.petcare.exception.InvalidUserException;
import com.petcare.model.User;

/**
 * Provides in-memory validation and authentication for a {@link User}.
 * The LoginServlet handles actual DB authentication separately.
 */
public class UserService implements UserOperations {

    private final User user;

    public UserService(User user) {
        this.user = user;
    }

    /**
     * Validates all user fields. Throws {@link InvalidUserException} on the
     * first failure so the caller knows exactly which field is invalid.
     */
    @Override
    public boolean validateUser() {

        if (!user.isValidName()) {
            throw new InvalidUserException("Name cannot be empty.");
        }

        if (!user.isValidUsername()) {
            throw new InvalidUserException(
                "Username must be 3–50 characters and contain only letters, digits, underscores, or hyphens.");
        }

        if (!user.isValidEmail()) {
            throw new InvalidUserException("Invalid email address.");
        }

        if (!user.isValidPassword()) {
            throw new InvalidUserException("Password must be at least 6 characters.");
        }

        return true;
    }

    /**
     * Checks that the supplied credential (email or username) and password
     * match the user object's stored values. Used for in-memory / demo checks.
     *
     * @param emailOrUsername email address or username
     * @param password        plain-text password
     * @return true if credentials match
     * @throws InvalidUserException if credentials are empty or do not match
     */
    @Override
    public boolean authenticate(String emailOrUsername, String password) {

        if (emailOrUsername == null || emailOrUsername.trim().isEmpty()) {
            throw new InvalidUserException("Email or username cannot be empty.");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new InvalidUserException("Password cannot be empty.");
        }

        boolean credentialMatch =
                emailOrUsername.equalsIgnoreCase(user.getEmail()) ||
                emailOrUsername.equalsIgnoreCase(user.getUsername());

        if (credentialMatch && password.equals(user.getPassword())) {
            return true;
        }

        throw new InvalidUserException("Invalid credentials. Please try again.");
    }
}