package com.tribe.onecolive.exception;

public class UnauthorizedChatAccessException extends RuntimeException {

  public UnauthorizedChatAccessException(String message) {
    super(message);
  }
}