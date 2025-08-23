package com.tribe.onecolive.exception;

/**
 * Exception thrown when tenant validation fails.
 */
public class TenantValidationException extends RuntimeException {
    
    /**
     * Constructs a new TenantValidationException with the specified detail message.
     * @param message the detail message
     */
    public TenantValidationException(final String message) {
        super(message);
    }
    
    /**
     * Constructs a new TenantValidationException with the specified detail message and cause.
     * @param message the detail message
     * @param cause the cause
     */
    public TenantValidationException(final String message, final Throwable cause) {
        super(message, cause);
    }
}