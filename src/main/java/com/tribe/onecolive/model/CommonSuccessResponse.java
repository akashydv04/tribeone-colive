package com.tribe.onecolive.model;

public class CommonSuccessResponse {
    private String message;
    private int statusCode;
    private String status;

    public String getMessage() {
        return message;
    }
    public int getStatusCode() {
        return statusCode;
    }
    public String getStatus() {
        return status;
    }
    public CommonSuccessResponse(String message, int statusCode, String status) {
        this.message = message;
        this.statusCode = statusCode;
        this.status = status;
    }
}
