package com.tribe.onecolive.model;


public class LoginUserDto {
    private String emailOrMobile;
    private String password;
    private String role; // Ensure this matches the JSON field name

    public String getEmailOrMobile() {
        return emailOrMobile;
    }

    public void setEmailOrMobile(String emailOrMobile) {
        this.emailOrMobile = emailOrMobile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() { // Ensure the name matches the JSON field name
        return role;
    }

    public void setRole(String role) { // Ensure the name matches the JSON field name
        this.role = role;
    }
}
