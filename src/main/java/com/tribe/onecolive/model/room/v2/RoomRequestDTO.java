package com.tribe.onecolive.model.room.v2;

import jakarta.validation.constraints.*;

public class RoomRequestDTO {
    
    @NotNull(message = "Property ID is required")
    private Long propertyId;
    
    @NotBlank(message = "Room number is required")
    @Size(min = 1, max = 10, message = "Room number must be between 1 and 10 characters")
    private String roomNumber;
    
    @NotNull(message = "Rent amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Rent amount must be greater than 0")
    private Double rentAmount;
    
    @NotNull(message = "Max occupancy is required")
    @Min(value = 1, message = "Max occupancy must be at least 1")
    @Max(value = 10, message = "Max occupancy cannot exceed 10")
    private Integer maxOccupancy;
    
    @Min(value = 0, message = "Current occupancy cannot be negative")
    private Integer currentOccupancy = 0;
    
    private String roomType = "Standard";
    private String description;
    private String amenities;
    
    // Constructors
    public RoomRequestDTO() {}
    
    public RoomRequestDTO(Long propertyId, String roomNumber, Double rentAmount, Integer maxOccupancy) {
        this.propertyId = propertyId;
        this.roomNumber = roomNumber;
        this.rentAmount = rentAmount;
        this.maxOccupancy = maxOccupancy;
    }
    
    // Getters and Setters
    public Long getPropertyId() {
        return propertyId;
    }
    
    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }
    
    public String getRoomNumber() {
        return roomNumber;
    }
    
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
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
    
    public String getRoomType() {
        return roomType;
    }
    
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getAmenities() {
        return amenities;
    }
    
    public void setAmenities(String amenities) {
        this.amenities = amenities;
    }
    
    @Override
    public String toString() {
        return "RoomRequestDTO{" +
                "propertyId=" + propertyId +
                ", roomNumber='" + roomNumber + '\'' +
                ", rentAmount=" + rentAmount +
                ", maxOccupancy=" + maxOccupancy +
                ", currentOccupancy=" + currentOccupancy +
                ", roomType='" + roomType + '\'' +
                '}';
    }
}