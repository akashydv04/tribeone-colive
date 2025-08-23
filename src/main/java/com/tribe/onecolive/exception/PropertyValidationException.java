package com.tribe.onecolive.exception;

/**
 * Exception thrown when property validation fails.
 */
public class PropertyValidationException extends RuntimeException {
    
    /**
     * Constructs a new PropertyValidationException with the specified detail message.
     * @param message the detail message
     */
    public PropertyValidationException(final String message) {
        super(message);
    }
    
    /**
     * Constructs a new PropertyValidationException with the specified detail message and cause.
     * @param message the detail message
     * @param cause the cause
     */
    public PropertyValidationException(final String message, final Throwable cause) {
        super(message, cause);
    }
}