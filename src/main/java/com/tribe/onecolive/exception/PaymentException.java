package com.tribe.onecolive.exception;

/**
 * Exception thrown when payment processing fails.
 */
public class PaymentException extends RuntimeException {

    /**
     * Constructs a new PaymentException with the specified detail message.
     * @param message the detail message
     */
    public PaymentException(final String message) {
        super(message);
    }
}
