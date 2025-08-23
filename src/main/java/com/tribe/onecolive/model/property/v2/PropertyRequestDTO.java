package com.tribe.onecolive.model.property.v2;

import jakarta.validation.constraints.*;
import java.util.List;

public class PropertyRequestDTO {
    
    @NotBlank(message = "Property name is required")
    @Size(min = 2, max = 100, message = "Property name must be between 2 and 100 characters")
    private String propertyName;
    
    @NotBlank(message = "Property address is required")
    @Size(min = 5, max = 255, message = "Property address must be between 5 and 255 characters")
    private String propertyAddress;
    
    private String propertyDescription;
    
    @NotNull(message = "Number of rooms is required")
    @Min(value = 1, message = "Property must have at least 1 room")
    @Max(value = 100, message = "Property cannot have more than 100 rooms")
    private Integer noOfRooms;
    
    @NotBlank(message = "Property type is required")
    private String propertyType;
    
    @NotBlank(message = "Property location is required")
    private String propertyLocation;
    
    @NotNull(message = "Price per room is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price per room must be greater than 0")
    private Double pricePerRoom;
    
    private String propertyImage;
    
    // Room configuration for auto-generation
    @Min(value = 1, message = "Max occupancy per room must be at least 1")
    @Max(value = 10, message = "Max occupancy per room cannot exceed 10")
    private Integer maxOccupancyPerRoom = 2; // Default to 2
    
    private String roomType = "Standard"; // Default room type
    
    private List<String> roomNumbers; // Optional: specify custom room numbers
    
    // Constructors
    public PropertyRequestDTO() {}
    
    public PropertyRequestDTO(String propertyName, String propertyAddress, String propertyDescription, 
                             Integer noOfRooms, String propertyType, String propertyLocation, 
                             Double pricePerRoom) {
        this.propertyName = propertyName;
        this.propertyAddress = propertyAddress;
        this.propertyDescription = propertyDescription;
        this.noOfRooms = noOfRooms;
        this.propertyType = propertyType;
        this.propertyLocation = propertyLocation;
        this.pricePerRoom = pricePerRoom;
    }
    
    // Getters and Setters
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
    
    public String getPropertyDescription() {
        return propertyDescription;
    }
    
    public void setPropertyDescription(String propertyDescription) {
        this.propertyDescription = propertyDescription;
    }
    
    public Integer getNoOfRooms() {
        return noOfRooms;
    }
    
    public void setNoOfRooms(Integer noOfRooms) {
        this.noOfRooms = noOfRooms;
    }
    
    public String getPropertyType() {
        return propertyType;
    }
    
    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType;
    }
    
    public String getPropertyLocation() {
        return propertyLocation;
    }
    
    public void setPropertyLocation(String propertyLocation) {
        this.propertyLocation = propertyLocation;
    }
    
    public Double getPricePerRoom() {
        return pricePerRoom;
    }
    
    public void setPricePerRoom(Double pricePerRoom) {
        this.pricePerRoom = pricePerRoom;
    }
    
    public String getPropertyImage() {
        return propertyImage;
    }
    
    public void setPropertyImage(String propertyImage) {
        this.propertyImage = propertyImage;
    }
    
    public Integer getMaxOccupancyPerRoom() {
        return maxOccupancyPerRoom;
    }
    
    public void setMaxOccupancyPerRoom(Integer maxOccupancyPerRoom) {
        this.maxOccupancyPerRoom = maxOccupancyPerRoom;
    }
    
    public String getRoomType() {
        return roomType;
    }
    
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }
    
    public List<String> getRoomNumbers() {
        return roomNumbers;
    }
    
    public void setRoomNumbers(List<String> roomNumbers) {
        this.roomNumbers = roomNumbers;
    }
    
    @Override
    public String toString() {
        return "PropertyRequestDTO{" +
                "propertyName='" + propertyName + '\'' +
                ", propertyAddress='" + propertyAddress + '\'' +
                ", noOfRooms=" + noOfRooms +
                ", propertyType='" + propertyType + '\'' +
                ", propertyLocation='" + propertyLocation + '\'' +
                ", pricePerRoom=" + pricePerRoom +
                ", maxOccupancyPerRoom=" + maxOccupancyPerRoom +
                '}';
    }
}