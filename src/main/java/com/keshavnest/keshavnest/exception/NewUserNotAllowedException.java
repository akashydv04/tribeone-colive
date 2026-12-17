package com.keshavnest.keshavnest.exception;

/** Exception thrown when a new user is not allowed to perform an action. */
public class NewUserNotAllowedException extends RuntimeException {

  /**
   * Constructs a new NewUserNotAllowedException with the specified detail message.
   *
   * @param message the detail message
   */
  public NewUserNotAllowedException(final String message) {
    super(message);
  }
}
