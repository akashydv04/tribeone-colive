package com.keshavnest.keshavnest.exception;

/** Exception thrown when room validation fails. */
public class RoomValidationException extends RuntimeException {

  /**
   * Constructs a new RoomValidationException with the specified detail message.
   *
   * @param message the detail message
   */
  public RoomValidationException(final String message) {
    super(message);
  }

  /**
   * Constructs a new RoomValidationException with the specified detail message and cause.
   *
   * @param message the detail message
   * @param cause the cause
   */
  public RoomValidationException(final String message, final Throwable cause) {
    super(message, cause);
  }
}