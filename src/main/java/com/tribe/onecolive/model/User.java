package com.tribe.onecolive.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;

import java.util.Collection;
import java.util.Collections; // Use Collections to return an empty list
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.stream.Collectors;

@Entity
@Table(name = "\"USER\"", indexes = {
    @Index(name = "idx_user_email", columnList = "email"),
    @Index(name = "idx_user_mobile", columnList = "mobileNumber"),
    @Index(name = "idx_user_firebase_uid", columnList = "firebaseUid")
})
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is mandatory")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    @Email(message = "Email should be valid")
    @Column(unique = true, nullable = false) // Changed nullable to false
    private String email;

    @Pattern(regexp = "^\\d{10}$", message = "Mobile number must be 10 digits")
    @Column(unique = true, nullable = false) // Changed nullable to false
    private String mobileNumber;

    @JsonIgnore
    @NotBlank(message = "Password is mandatory")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();
    @JsonIgnore
    private String role;
    private String nickname;
    private String dateOfBirth;
    private String gender;
    private String date_of_onboarding;
    private String firebaseUid;
    @Column(name = "profile_image")
      private String profileImage;
    private boolean isNewUser;

    // Getters and Setters

    public String dateOfOnboarding(){
        return date_of_onboarding == null ? "" : date_of_onboarding;
    }

    public void setDateOfOnboarding(String date_of_onboarding){
        this.date_of_onboarding = date_of_onboarding;
    }

    public String getProfileImage(){
        return profileImage;
    }
    public void setProfileImage(String profileImage){
        this.profileImage = profileImage;
    }

    public String getFirebaseUid() {
        return firebaseUid;
    }
    public void setFirebaseUid(String firebaseUid) {
        this.firebaseUid = firebaseUid;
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
    public String getGender() {
        return gender;
    }
    public void setGender(String gender) {
        this.gender = gender;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @JsonIgnore
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Convert roles to authorities with ROLE_ prefix for Spring Security
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());
    }

    @JsonIgnore
    @Override
    public String getUsername() {
        return (email != null && !email.isEmpty()) ? email : mobileNumber;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonExpired() {
        return true; // Assume account is non-expired
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonLocked() {
        return true; // Assume account is non-locked
    }

    @JsonIgnore
    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Assume credentials are non-expired
    }

    @JsonIgnore
    @Override
    public boolean isEnabled() {
        return true; // Assume account is enabled
    }

    public String getLoggedInRole() {
        return role;
    }

    public void setLoggedInRole(String loggedInRole) {
        this.role = loggedInRole;
    }

    public boolean isNewUser() {
        return isNewUser;
    }
    public void setNewUser(boolean isNewUser) {
        this.isNewUser = isNewUser;
    }
}
