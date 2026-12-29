package com.tribe.onecolive.model.tenant.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateTenantProfileRequest {

  @NotNull(message = "Tenant ID is required")
  private Long tenantId;

  @NotBlank(message = "Tenant name is required")
  @Size(min = 2, max = 100, message = "Tenant name must be between 2 and 100 characters")
  private String tenantName;

  private String tenantImage;

  @Email(message = "Email should be valid")
  private String email;

  @Size(min = 10, max = 15, message = "Mobile number must be between 10 and 15 characters")
  private String mobileNumber;

  private String address;

  public Long getTenantId() {
    return tenantId;
  }

  public void setTenantId(Long tenantId) {
    this.tenantId = tenantId;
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

  public String getMobileNumber() {
    return mobileNumber;
  }

  public void setMobileNumber(String mobileNumber) {
    this.mobileNumber = mobileNumber;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }
}
