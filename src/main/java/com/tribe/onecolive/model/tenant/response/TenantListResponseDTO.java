package com.tribe.onecolive.model.tenant.response;

public class TenantListResponseDTO {
  private Long id;
  private String tenantName;
  private String email;
  private String mobileNumber;
  private String roomId;
  private String roomOccupancy;
  private String address;
  private String tenantImage;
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

  public String getMobileNumber() {
    return mobileNumber;
  }

  public void setMobileNumber(String mobileNumber) {
    this.mobileNumber = mobileNumber;
  }

  public String getRoomId() {
    return roomId;
  }

  public void setRoomId(String roomId) {
    this.roomId = roomId;
  }

  public String getRoomOccupancy() {
    return roomOccupancy;
  }

  public void setRoomOccupancy(String roomOccupancy) {
    this.roomOccupancy = roomOccupancy;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public String getTenantImage() {
    return tenantImage;
  }

  public void setTenantImage(String tenantImage) {
    this.tenantImage = tenantImage;
  }

  public TenantRentSummaryDTO getRentSummary() {
    return rentSummary;
  }

  public void setRentSummary(TenantRentSummaryDTO rentSummary) {
    this.rentSummary = rentSummary;
  }
}