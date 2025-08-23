package com.tribe.onecolive.exception;

/**
 * Exception thrown when there are room occupancy related errors.
 */
public class RoomOccupancyException extends RuntimeException {
    
    /**
     * Constructs a new RoomOccupancyException with the specified detail message.
     * @param message the detail message
     */
    public RoomOccupancyException(final String message) {
        super(message);
    }
    
    /**
     * Constructs a new RoomOccupancyException with the specified detail message and cause.
     * @param message the detail message
     * @param cause the cause
     */
    public RoomOccupancyException(final String message, final Throwable cause) {
        super(message, cause);
    }
}