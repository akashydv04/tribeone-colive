package com.tribe.onecolive.model;

public class LoginResponse {
    private String token;
    private String refreshToken;
    private long expiresIn;
    private String role;
    private boolean isNewUser;

    public String getRefreshToken() {
        return refreshToken;
    }
    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isNewUser() {
        return isNewUser;
    }
    public void setNewUser(boolean isNewUser) {
        this.isNewUser = isNewUser;
    }
    
}
