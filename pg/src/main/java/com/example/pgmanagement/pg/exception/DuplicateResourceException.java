package com.example.pgmanagement.pg.exception;

/**
 * Exception thrown when a resource creation fails due to a unique constraint violation.
 */
public class DuplicateResourceException extends RuntimeException {
    
    public DuplicateResourceException(String message) {
        super(message);
    }
}
