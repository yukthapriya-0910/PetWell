package com.petcare.service;

public interface UserOperations {

    /**
     * Validates all fields of the associated User object.
     * Throws {@link com.petcare.exception.InvalidUserException} on failure.
     *
     * @return true if valid
     */
    boolean validateUser();

    /**
     * Checks that the supplied email and password match the user's credentials.
     * Throws {@link com.petcare.exception.InvalidUserException} on mismatch.
     *
     * @param emailOrUsername email address or username
     * @param password        plain-text password
     * @return true if authenticated
     */
    boolean authenticate(String emailOrUsername, String password);
}
