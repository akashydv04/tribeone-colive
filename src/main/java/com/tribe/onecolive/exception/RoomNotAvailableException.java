package com.tribe.onecolive.exception;

/**
 * Exception thrown when a room is not available for assignment.
 */
public class RoomNotAvailableException extends RuntimeException {

    /**
     * Constructs a new RoomNotAvailableException with the specified detail
     * message.
     * @param message the detail message
     */
    public RoomNotAvailableException(final String message) {
        super(message);
    }

    /**
     * Constructs a new RoomNotAvailableException with the specified detail
     * message and cause.
     * @param message the detail message
     * @param cause the cause
     */
    public RoomNotAvailableException(final String message,
                                     final Throwable cause) {
        super(message, cause);
    }
}