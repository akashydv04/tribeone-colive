package com.tribe.onecolive.model.room.v2;

import com.tribe.onecolive.model.room.RoomStatus;
import java.time.LocalDateTime;

public class RoomResponseDTO {
    
    private Long id;
    private String uniqueRoomId;
    private String roomNumber;
    private RoomStatus status;
    private Double rentAmount;
    private Integer maxOccupancy;
    private Integer currentOccupancy;
    private String roomType;
    private String description;
    private String amenities;
    
    // Property information
    private Long propertyId;
    private String propertyName;
    
    // Calculated fields
    private Boolean isAvailable;
    private Boolean hasAvailableSpace;
    private Double occupancyRate;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public RoomResponseDTO() {}
    
    public RoomResponseDTO(Long id, String uniqueRoomId, String roomNumber, RoomStatus status, 
                          Double rentAmount, Integer maxOccupancy, Integer currentOccupancy) {
        this.id = id;
        this.uniqueRoomId = uniqueRoomId;
        this.roomNumber = roomNumber;
        this.status = status;
        this.rentAmount = rentAmount;
        this.maxOccupancy = maxOccupancy;
        this.currentOccupancy = currentOccupancy;
        this.isAvailable = (status == RoomStatus.AVAILABLE);
        this.hasAvailableSpace = (currentOccupancy < maxOccupancy);
        this.occupancyRate = maxOccupancy > 0 ? (double) currentOccupancy / maxOccupancy * 100 : 0.0;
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
        this.isAvailable = (status == RoomStatus.AVAILABLE);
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
        updateCalculatedFields();
    }
    
    public Integer getCurrentOccupancy() {
        return currentOccupancy;
    }
    
    public void setCurrentOccupancy(Integer currentOccupancy) {
        this.currentOccupancy = currentOccupancy;
        updateCalculatedFields();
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
    
    public Boolean getIsAvailable() {
        return isAvailable;
    }
    
    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
    
    public Boolean getHasAvailableSpace() {
        return hasAvailableSpace;
    }
    
    public void setHasAvailableSpace(Boolean hasAvailableSpace) {
        this.hasAvailableSpace = hasAvailableSpace;
    }
    
    public Double getOccupancyRate() {
        return occupancyRate;
    }
    
    public void setOccupancyRate(Double occupancyRate) {
        this.occupancyRate = occupancyRate;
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
    
    // Helper methods
    private void updateCalculatedFields() {
        if (maxOccupancy != null && currentOccupancy != null) {
            this.hasAvailableSpace = (currentOccupancy < maxOccupancy);
            this.occupancyRate = maxOccupancy > 0 ? (double) currentOccupancy / maxOccupancy * 100 : 0.0;
        }
    }
    
    @Override
    public String toString() {
        return "RoomResponseDTO{" +
                "id=" + id +
                ", uniqueRoomId='" + uniqueRoomId + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", status=" + status +
                ", rentAmount=" + rentAmount +
                ", maxOccupancy=" + maxOccupancy +
                ", currentOccupancy=" + currentOccupancy +
                ", isAvailable=" + isAvailable +
                ", propertyId=" + propertyId +
                '}';
    }
}