package com.keshavnest.keshavnest.model.room.dto;

import com.keshavnest.keshavnest.model.room.RoomStatus;
import com.keshavnest.keshavnest.model.room.RoomType;
import java.util.List;

public class RoomDetailsResponse {
  private Long id;
  private String uniqueRoomId;
  private String roomNumber;
  private RoomStatus status;
  private Long propertyId;
  private Double rentAmount;
  private Integer maxOccupancy;
  private Integer currentOccupancy;
  private RoomType roomType;
  private String roomDescription;
  private List<Long> tenantIds;
  private int availableSpots;
  private boolean isOccupied;
  private boolean canAccommodateMoreTenants;

  public RoomDetailsResponse() {}

  public RoomDetailsResponse(
      Long id,
      String uniqueRoomId,
      String roomNumber,
      RoomStatus status,
      Long propertyId,
      Double rentAmount,
      Integer maxOccupancy,
      Integer currentOccupancy,
      RoomType roomType,
      String roomDescription,
      List<Long> tenantIds,
      int availableSpots,
      boolean isOccupied,
      boolean canAccommodateMoreTenants) {
    this.id = id;
    this.uniqueRoomId = uniqueRoomId;
    this.roomNumber = roomNumber;
    this.status = status;
    this.propertyId = propertyId;
    this.rentAmount = rentAmount;
    this.maxOccupancy = maxOccupancy;
    this.currentOccupancy = currentOccupancy;
    this.roomType = roomType;
    this.roomDescription = roomDescription;
    this.tenantIds = tenantIds;
    this.availableSpots = availableSpots;
    this.isOccupied = isOccupied;
    this.canAccommodateMoreTenants = canAccommodateMoreTenants;
  }

  // Getters and Setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getUniqueRoomId() {
    return uniqueRoomId;
  }

  public void setUniqueRoomId(String uniqueRoomId) {
    this.uniqueRoomId = uniqueRoomId;
  }

  public String getRoomNumber() {
    return roomNumber;
  }

  public void setRoomNumber(String roomNumber) {
    this.roomNumber = roomNumber;
  }

  public RoomStatus getStatus() {
    return status;
  }

  public void setStatus(RoomStatus status) {
    this.status = status;
  }

  public Long getPropertyId() {
    return propertyId;
  }

  public void setPropertyId(Long propertyId) {
    this.propertyId = propertyId;
  }

  public Double getRentAmount() {
    return rentAmount;
  }

  public void setRentAmount(Double rentAmount) {
    this.rentAmount = rentAmount;
  }

  public Integer getMaxOccupancy() {
    return maxOccupancy;
  }

  public void setMaxOccupancy(Integer maxOccupancy) {
    this.maxOccupancy = maxOccupancy;
  }

  public Integer getCurrentOccupancy() {
    return currentOccupancy;
  }

  public void setCurrentOccupancy(Integer currentOccupancy) {
    this.currentOccupancy = currentOccupancy;
  }

  public RoomType getRoomType() {
    return roomType;
  }

  public void setRoomType(RoomType roomType) {
    this.roomType = roomType;
  }

  public String getRoomDescription() {
    return roomDescription;
  }

  public void setRoomDescription(String roomDescription) {
    this.roomDescription = roomDescription;
  }

  public List<Long> getTenantIds() {
    return tenantIds;
  }

  public void setTenantIds(List<Long> tenantIds) {
    this.tenantIds = tenantIds;
  }

  public int getAvailableSpots() {
    return availableSpots;
  }

  public void setAvailableSpots(int availableSpots) {
    this.availableSpots = availableSpots;
  }

  public boolean isOccupied() {
    return isOccupied;
  }

  public void setOccupied(boolean occupied) {
    isOccupied = occupied;
  }

  public boolean isCanAccommodateMoreTenants() {
    return canAccommodateMoreTenants;
  }

  public void setCanAccommodateMoreTenants(boolean canAccommodateMoreTenants) {
    this.canAccommodateMoreTenants = canAccommodateMoreTenants;
  }
}
