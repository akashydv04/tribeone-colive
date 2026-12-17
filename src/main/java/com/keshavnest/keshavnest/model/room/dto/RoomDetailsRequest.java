package com.keshavnest.keshavnest.model.room.dto;

import com.keshavnest.keshavnest.model.room.RoomType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class RoomDetailsRequest {

  @NotNull(message = "Room number is required") @Size(min = 1, max = 10, message = "Room number must be between 1 and 10 characters")
  private String roomNumber;

  @NotNull(message = "Room type is required") private RoomType roomType;

  @Positive(message = "Rent amount must be positive") private Double rentAmount;

  @Size(max = 500, message = "Room description cannot exceed 500 characters")
  private String roomDescription;

  public RoomDetailsRequest() {}

  public RoomDetailsRequest(
      String roomNumber, RoomType roomType, Double rentAmount, String roomDescription) {
    this.roomNumber = roomNumber;
    this.roomType = roomType;
    this.rentAmount = rentAmount;
    this.roomDescription = roomDescription;
  }

  // Getters and Setters
  public String getRoomNumber() {
    return roomNumber;
  }

  public void setRoomNumber(String roomNumber) {
    this.roomNumber = roomNumber;
  }

  public RoomType getRoomType() {
    return roomType;
  }

  public void setRoomType(RoomType roomType) {
    this.roomType = roomType;
  }

  public Double getRentAmount() {
    return rentAmount;
  }

  public void setRentAmount(Double rentAmount) {
    this.rentAmount = rentAmount;
  }

  public String getRoomDescription() {
    return roomDescription;
  }

  public void setRoomDescription(String roomDescription) {
    this.roomDescription = roomDescription;
  }
}
