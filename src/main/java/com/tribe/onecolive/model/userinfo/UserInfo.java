package com.tribe.onecolive.model.userinfo;

import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.banking.BankDetailsResponse.BankDetails;

public class UserInfo {
    private Long id;
    private String name;
    private String email;
    private String mobileNumber;
    private String nickname;
    private String dateOfBirth;
    private String gender;
    private String profileImage;
    private boolean isNewUser;
    private BankDetails bankDetails;

    // Constructor to populate UserInfo from User
    public UserInfo(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.mobileNumber = user.getMobileNumber();
        this.nickname = user.getNickname();
        this.dateOfBirth = user.getDateOfBirth().toString();
        this.gender = user.getGender();
        this.profileImage = user.getProfileImage();
        this.isNewUser = user.isNewUser();// Assuming bankDetails is a BankDetailsResponse.BankDetails object
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public boolean isNewUser() {
        return isNewUser;
    }

    public void setNewUser(boolean isNewUser) {
        this.isNewUser = isNewUser;
    }

    public BankDetails getBankDetails() {
        return bankDetails;
    }
    public void setBankDetails(BankDetails bankDetails) {
        this.bankDetails = bankDetails;
    }
}
