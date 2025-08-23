package com.tribe.onecolive.model.tenant.v2;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class TenantRequestDTO {
    
    @NotNull(message = "Property ID is required")
    private Long propertyId;
    
    @NotBlank(message = "Room unique ID is required")
    private String roomUniqueId;
    
    @NotBlank(message = "Tenant name is required")
    @Size(min = 2, max = 100, message = "Tenant name must be between 2 and 100 characters")
    private String tenantName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid phone number")
    private String phoneNumber;
    
    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Tenant must be at least 18 years old")
    @Max(value = 100, message = "Age cannot exceed 100")
    private Integer age;
    
    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "^(Male|Female|Other)$", message = "Gender must be Male, Female, or Other")
    private String gender;
    
    private String occupation;
    private String emergencyContact;
    private String emergencyContactPhone;
    
    @NotNull(message = "Move-in date is required")
    @Future(message = "Move-in date must be in the future")
    private LocalDate moveInDate;
    
    private LocalDate moveOutDate;
    
    @NotNull(message = "Security deposit is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Security deposit cannot be negative")
    private Double securityDeposit;
    
    // Optional: Override calculated rent amount
    @DecimalMin(value = "0.0", inclusive = false, message = "Rent amount must be greater than 0")
    private Double customRentAmount;
    
    private String specialRequests;
    private String documents; // JSON string or comma-separated list
    
    // Lease terms
    @Min(value = 1, message = "Lease duration must be at least 1 month")
    @Max(value = 60, message = "Lease duration cannot exceed 60 months")
    private Integer leaseDurationMonths = 12; // Default to 12 months
    
    private Boolean agreesToTerms = false;
    
    // Constructors
    public TenantRequestDTO() {}
    
    public TenantRequestDTO(Long propertyId, String roomUniqueId, String tenantName, 
                           String email, String phoneNumber, Integer age, String gender, 
                           LocalDate moveInDate, Double securityDeposit) {
        this.propertyId = propertyId;
        this.roomUniqueId = roomUniqueId;
        this.tenantName = tenantName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.age = age;
        this.gender = gender;
        this.moveInDate = moveInDate;
        this.securityDeposit = securityDeposit;
    }
    
    // Getters and Setters
    public Long getPropertyId() {
        return propertyId;
    }
    
    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }
    
    public String getRoomUniqueId() {
        return roomUniqueId;
    }
    
    public void setRoomUniqueId(String roomUniqueId) {
        this.roomUniqueId = roomUniqueId;
    }
    
    public String getTenantName() {
        return tenantName;
    }
    
    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public Integer getAge() {
        return age;
    }
    
    public void setAge(Integer age) {
        this.age = age;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public String getOccupation() {
        return occupation;
    }
    
    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }
    
    public String getEmergencyContact() {
        return emergencyContact;
    }
    
    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }
    
    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }
    
    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }
    
    public LocalDate getMoveInDate() {
        return moveInDate;
    }
    
    public void setMoveInDate(LocalDate moveInDate) {
        this.moveInDate = moveInDate;
    }
    
    public LocalDate getMoveOutDate() {
        return moveOutDate;
    }
    
    public void setMoveOutDate(LocalDate moveOutDate) {
        this.moveOutDate = moveOutDate;
    }
    
    public Double getSecurityDeposit() {
        return securityDeposit;
    }
    
    public void setSecurityDeposit(Double securityDeposit) {
        this.securityDeposit = securityDeposit;
    }
    
    public Double getCustomRentAmount() {
        return customRentAmount;
    }
    
    public void setCustomRentAmount(Double customRentAmount) {
        this.customRentAmount = customRentAmount;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    public String getDocuments() {
        return documents;
    }
    
    public void setDocuments(String documents) {
        this.documents = documents;
    }
    
    public Integer getLeaseDurationMonths() {
        return leaseDurationMonths;
    }
    
    public void setLeaseDurationMonths(Integer leaseDurationMonths) {
        this.leaseDurationMonths = leaseDurationMonths;
    }
    
    public Boolean getAgreesToTerms() {
        return agreesToTerms;
    }
    
    public void setAgreesToTerms(Boolean agreesToTerms) {
        this.agreesToTerms = agreesToTerms;
    }
    
    @Override
    public String toString() {
        return "TenantRequestDTO{" +
                "propertyId=" + propertyId +
                ", roomUniqueId='" + roomUniqueId + '\'' +
                ", tenantName='" + tenantName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", age=" + age +
                ", gender='" + gender + '\'' +
                ", moveInDate=" + moveInDate +
                ", securityDeposit=" + securityDeposit +
                ", leaseDurationMonths=" + leaseDurationMonths +
                '}';
    }
}