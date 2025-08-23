package com.tribe.onecolive.model.tenant.v2;

import com.tribe.onecolive.model.room.v2.RoomResponseDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TenantResponseDTO {
    
    private Long id;
    private String tenantName;
    private String email;
    private String phoneNumber;
    private Integer age;
    private String gender;
    private String occupation;
    private String emergencyContact;
    private String emergencyContactPhone;
    
    // Property and Room information
    private Long propertyId;
    private String propertyName;
    private String propertyAddress;
    private RoomResponseDTO room;
    
    // Lease information
    private LocalDate moveInDate;
    private LocalDate moveOutDate;
    private Double rentAmount;
    private Double securityDeposit;
    private Integer leaseDurationMonths;
    private String leaseStatus;
    
    // Additional information
    private String specialRequests;
    private String documents;
    private Boolean agreesToTerms;
    private String tenantStatus; // ACTIVE, INACTIVE, PENDING, TERMINATED
    
    // Financial information
    private Double totalAmountPaid;
    private Double outstandingAmount;
    private LocalDate lastPaymentDate;
    private LocalDate nextDueDate;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public TenantResponseDTO() {}
    
    public TenantResponseDTO(Long id, String tenantName, String email, String phoneNumber, 
                            Integer age, String gender, LocalDate moveInDate, 
                            Double rentAmount, Double securityDeposit) {
        this.id = id;
        this.tenantName = tenantName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.age = age;
        this.gender = gender;
        this.moveInDate = moveInDate;
        this.rentAmount = rentAmount;
        this.securityDeposit = securityDeposit;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public Long getPropertyId() {
        return propertyId;
    }
    
    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }
    
    public String getPropertyName() {
        return propertyName;
    }
    
    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }
    
    public String getPropertyAddress() {
        return propertyAddress;
    }
    
    public void setPropertyAddress(String propertyAddress) {
        this.propertyAddress = propertyAddress;
    }
    
    public RoomResponseDTO getRoom() {
        return room;
    }
    
    public void setRoom(RoomResponseDTO room) {
        this.room = room;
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
    
    public Double getRentAmount() {
        return rentAmount;
    }
    
    public void setRentAmount(Double rentAmount) {
        this.rentAmount = rentAmount;
    }
    
    public Double getSecurityDeposit() {
        return securityDeposit;
    }
    
    public void setSecurityDeposit(Double securityDeposit) {
        this.securityDeposit = securityDeposit;
    }
    
    public Integer getLeaseDurationMonths() {
        return leaseDurationMonths;
    }
    
    public void setLeaseDurationMonths(Integer leaseDurationMonths) {
        this.leaseDurationMonths = leaseDurationMonths;
    }
    
    public String getLeaseStatus() {
        return leaseStatus;
    }
    
    public void setLeaseStatus(String leaseStatus) {
        this.leaseStatus = leaseStatus;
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
    
    public Boolean getAgreesToTerms() {
        return agreesToTerms;
    }
    
    public void setAgreesToTerms(Boolean agreesToTerms) {
        this.agreesToTerms = agreesToTerms;
    }
    
    public String getTenantStatus() {
        return tenantStatus;
    }
    
    public void setTenantStatus(String tenantStatus) {
        this.tenantStatus = tenantStatus;
    }
    
    public Double getTotalAmountPaid() {
        return totalAmountPaid;
    }
    
    public void setTotalAmountPaid(Double totalAmountPaid) {
        this.totalAmountPaid = totalAmountPaid;
    }
    
    public Double getOutstandingAmount() {
        return outstandingAmount;
    }
    
    public void setOutstandingAmount(Double outstandingAmount) {
        this.outstandingAmount = outstandingAmount;
    }
    
    public LocalDate getLastPaymentDate() {
        return lastPaymentDate;
    }
    
    public void setLastPaymentDate(LocalDate lastPaymentDate) {
        this.lastPaymentDate = lastPaymentDate;
    }
    
    public LocalDate getNextDueDate() {
        return nextDueDate;
    }
    
    public void setNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "TenantResponseDTO{" +
                "id=" + id +
                ", tenantName='" + tenantName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", age=" + age +
                ", gender='" + gender + '\'' +
                ", propertyId=" + propertyId +
                ", moveInDate=" + moveInDate +
                ", rentAmount=" + rentAmount +
                ", tenantStatus='" + tenantStatus + '\'' +
                '}';
    }
}