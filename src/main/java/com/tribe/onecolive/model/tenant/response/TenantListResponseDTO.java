package com.tribe.onecolive.model.tenant.response;

public class TenantListResponseDTO {
  private Long id;
  private Long userId;
  private String tenantName;
  private String email;
  private String mobileNumber;
  private String roomId;
  private String roomOccupancy;
  private String address;
  private String tenantImage;
  private String dateOfBirth;
  private String jobAddress;
  private String occupation;
  private String gender;
  private String addressProofType;
  private String ownerEmail;
  private String ownerMobileNumber;
  private TenantRentSummaryDTO rentSummary;

  public TenantListResponseDTO() {}

  public TenantListResponseDTO(
      Long id,
      String tenantName,
      String email,
      String mobileNumber,
      String roomId,
      String roomOccupancy,
      String address,
      String tenantImage,
      TenantRentSummaryDTO rentSummary) {
    this.id = id;
    this.tenantName = tenantName;
    this.email = email;
    this.mobileNumber = mobileNumber;
    this.roomId = roomId;
    this.roomOccupancy = roomOccupancy;
    this.address = address;
    this.tenantImage = tenantImage;
    this.rentSummary = rentSummary;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public Long getUserId() { return userId; }
  public void setUserId(Long userId) { this.userId = userId; }

  public String getTenantName() { return tenantName; }
  public void setTenantName(String tenantName) { this.tenantName = tenantName; }

  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }

  public String getMobileNumber() { return mobileNumber; }
  public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

  public String getRoomId() { return roomId; }
  public void setRoomId(String roomId) { this.roomId = roomId; }

  public String getRoomOccupancy() { return roomOccupancy; }
  public void setRoomOccupancy(String roomOccupancy) { this.roomOccupancy = roomOccupancy; }

  public String getAddress() { return address; }
  public void setAddress(String address) { this.address = address; }

  public String getTenantImage() { return tenantImage; }
  public void setTenantImage(String tenantImage) { this.tenantImage = tenantImage; }

  public String getDateOfBirth() { return dateOfBirth; }
  public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

  public String getJobAddress() { return jobAddress; }
  public void setJobAddress(String jobAddress) { this.jobAddress = jobAddress; }

  public String getOccupation() { return occupation; }
  public void setOccupation(String occupation) { this.occupation = occupation; }

  public String getGender() { return gender; }
  public void setGender(String gender) { this.gender = gender; }

  public String getAddressProofType() { return addressProofType; }
  public void setAddressProofType(String addressProofType) { this.addressProofType = addressProofType; }

  public String getOwnerEmail() { return ownerEmail; }
  public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

  public String getOwnerMobileNumber() { return ownerMobileNumber; }
  public void setOwnerMobileNumber(String ownerMobileNumber) { this.ownerMobileNumber = ownerMobileNumber; }

  public TenantRentSummaryDTO getRentSummary() { return rentSummary; }
  public void setRentSummary(TenantRentSummaryDTO rentSummary) { this.rentSummary = rentSummary; }
}
