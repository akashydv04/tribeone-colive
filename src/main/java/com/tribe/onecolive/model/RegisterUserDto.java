package com.tribe.onecolive.model;


import java.util.Set;

public class RegisterUserDto {
    private String email;
    private String mobileNumber;
    
    private String password;
    
    private String fullName;

    private Set<Role> roles;

    private String date_of_onboarding;

    public String getDateOfOnboarding() {
        return date_of_onboarding;
    }

    public void setDateOfOnboarding(String date_of_onboarding) {
        this.date_of_onboarding = date_of_onboarding;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

}
