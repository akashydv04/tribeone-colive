package com.tribe.onecolive.exception;

public class NewUserNotAllowedException extends RuntimeException {

    public NewUserNotAllowedException(String message) {
        super(message);
    }
}
