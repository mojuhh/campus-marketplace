package com.campusmarketplace.bl.strategy;

/**
 * GoF Strategy + GRASP Protected Variation for password hashing and verification.
 */
public interface PasswordHasher {
    String hash(String rawPassword);
    boolean matches(String rawPassword, String passwordHash);
}
