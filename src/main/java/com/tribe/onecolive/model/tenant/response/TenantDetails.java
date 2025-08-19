package com.tribe.onecolive.model.tenant.response;

import jakarta.persistence.*;

@Entity
@Table(name = "tenant_details", indexes = {
    @Index(name = "idx_tenant_user_id", columnList = "userId"),
    @Index(name = "idx_tenant_email", columnList = "email"),
    @Index(name = "idx_tenant_mobile", columnList = "mobileNumber"),
    @Index(name = "idx_tenant_room_id", columnList = "roomId"),
    @Index(name = "idx_tenant_rent_paid", columnList = "isRentPaid")
})
public class TenantDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String tenantName;
    @Column
    private String tenantImage;
    private String email; // Optional field
    private String dateOfBirth;
    private String address;
    private String jobAddress;
    private String occupation;
    private String gender;
    private String addressProofType;
    private String mobileNumber;
    private String roomOccupancy;
    private String roomId;

    private Double roomRentAmount; // New field
    private Double totalPendingAmount; // New field
    private Boolean isRentPaid; // New field
    @Column
    private String tenantKycDocImage;

    // Getters and setters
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

    public String getTenantImage() {
        return tenantImage;
    }

    public void setTenantImage(String tenantImage) {
        this.tenantImage = tenantImage;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getJobAddress() {
        return jobAddress;
    }

    public void setJobAddress(String jobAddress) {
        this.jobAddress = jobAddress;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddressProofType() {
        return addressProofType;
    }

    public void setAddressProofType(String addressProofType) {
        this.addressProofType = addressProofType;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRoomOccupancy() {
        return roomOccupancy;
    }

    public void setRoomOccupancy(String roomOccupancy) {
        this.roomOccupancy = roomOccupancy;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public Double getRoomRentAmount() {
        return roomRentAmount == null ? 0.0 : roomRentAmount;
    }
    public void setRoomRentAmount(Double roomRentAmount) {
        this.roomRentAmount = roomRentAmount;
    }
    public Double getTotalPendingAmount() {
        return totalPendingAmount == null ? 0.0 : totalPendingAmount;
    }
    public void setTotalPendingAmount(Double totalPendingAmount) {
        this.totalPendingAmount = totalPendingAmount;
    }
    public Boolean getIsRentPaid() {
        return isRentPaid;
    }
    public void setIsRentPaid(Boolean isRentPaid) {
        this.isRentPaid = isRentPaid;
    }
    public String getTenantKycDocImage() {
        return tenantKycDocImage;
    }
    public void setTenantKycDocImage(String tenantKycDocImage) {
        this.tenantKycDocImage = tenantKycDocImage;
    }

}
