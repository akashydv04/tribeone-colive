package com.tribe.onecolive.model;

public class ValidateTokenResponse {
    private boolean isValid;
    private String token;
    private String message;

    public boolean isValid() {
        return isValid;
    }

    public String getToken() {
        return token;
    }

    public String getMessage() {
        return message;
    }
    
    public ValidateTokenResponse(boolean isValid, String token, String message) {
        this.isValid = isValid;
        this.token = token;
        this.message = message;
    }
}
