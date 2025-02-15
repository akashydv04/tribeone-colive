package com.tribe.onecolive.model;

import java.util.Date;

public class UserProfileDto {
    private Long id;
    private String fullName;
    private String nickname;
    private String dateOfBirth;
    private String email;
    private String mobileNumber;
    private String gender;
    private String profileImage;
    private String role; // Assuming a single role for simplicity
    
    public UserProfileDto(Long id, String name, String nickname, String dateOfBirth, String email, String mobileNumber, String gender, String role, String profileImage){
        this.id = id;
        this.fullName = name;
        this.nickname = nickname;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.gender = gender;
        this.role = role;
        this.dateOfBirth = dateOfBirth;
        this.profileImage = profileImage;
    }

    // Getters and setters

    public String getProfileImage(){
        return profileImage;
    }
    public void setProfileImage(String profileImage){
        this.profileImage = profileImage;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getDateOfBirth() {
        return dateOfBirth == null ? "" : dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
