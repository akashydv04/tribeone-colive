package com.keshavnest.keshavnest.model.room.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class AssignTenantRequest {

  @NotNull(message = "Tenant ID is required") @Positive(message = "Tenant ID must be positive") private Long tenantId;

  @NotNull(message = "Room ID is required") @Positive(message = "Room ID must be positive") private Long roomId;

  private String roomNumber; // Optional: for easier identification

  public AssignTenantRequest() {}

  public AssignTenantRequest(Long tenantId, Long roomId, String roomNumber) {
    this.tenantId = tenantId;
    this.roomId = roomId;
    this.roomNumber = roomNumber;
  }

  // Getters and Setters
  public Long getTenantId() {
    return tenantId;
  }

  public void setTenantId(Long tenantId) {
    this.tenantId = tenantId;
  }

  public Long getRoomId() {
    return roomId;
  }

  public void setRoomId(Long roomId) {
    this.roomId = roomId;
  }

  public String getRoomNumber() {
    return roomNumber;
  }

  public void setRoomNumber(String roomNumber) {
    this.roomNumber = roomNumber;
  }
}
