package com.tribe.onecolive.model;

/**
 * Error response model that matches Flutter client expectations.
 * 
 * This class provides a consistent error response format across all API endpoints,
 * ensuring compatibility with the Flutter error handling system.
 */
public class ErrorResponse {
    private String message;
    private String details;
    private String errorCode;
    private int statusCode;

    /**
     * Default constructor.
     */
    public ErrorResponse() {
    }

    /**
     * Constructor with message and details.
     *
     * @param message the error message
     * @param details the error details
     */
    public ErrorResponse(final String message, final String details) {
        this.message = message;
        this.details = details;
    }

    /**
     * Constructor with all fields.
     *
     * @param message the error message
     * @param details the error details
     * @param errorCode the error code
     */
    public ErrorResponse(final String message, final String details, final String errorCode) {
        this.message = message;
        this.details = details;
        this.errorCode = errorCode;
    }

    /**
     * Constructor with all fields including status code.
     *
     * @param message the error message
     * @param details the error details
     * @param errorCode the error code
     * @param statusCode the HTTP status code
     */
    public ErrorResponse(final String message, final String details, final String errorCode, final int statusCode) {
        this.message = message;
        this.details = details;
        this.errorCode = errorCode;
        this.statusCode = statusCode;
    }

    // Getters and setters
    public String getMessage() {
        return message;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(final String details) {
        this.details = details;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(final String errorCode) {
        this.errorCode = errorCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(final int statusCode) {
        this.statusCode = statusCode;
    }
}

