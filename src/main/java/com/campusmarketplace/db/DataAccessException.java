package com.campusmarketplace.db;

/**
 * Unchecked exception wrapping database I/O and SQL errors.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
