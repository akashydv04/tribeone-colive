package com.keshavnest.keshavnest.exception;

/** Exception thrown when a maximum limit is exceeded. */
public class MaxLimitException extends RuntimeException {

  /**
   * Constructs a new MaxLimitException with the specified detail message.
   *
   * @param message the detail message
   */
  public MaxLimitException(final String message) {
    super(message);
  }
}
