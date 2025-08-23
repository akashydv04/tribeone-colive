package com.tribe.onecolive.model.property.v2;

import com.tribe.onecolive.model.room.v2.RoomResponseDTO;
import java.time.LocalDateTime;
import java.util.List;

public class PropertyResponseDTO {
    
    private Long id;
    private String propertyName;
    private String propertyAddress;
    private String propertyDescription;
    private Integer noOfRooms;
    private String propertyType;
    private String propertyLocation;
    private String propertyStatus;
    private Double pricePerRoom;
    private String propertyImage;
    private String userId;
    
    // Room-related information
    private List<RoomResponseDTO> rooms;
    private Integer totalRooms;
    private Integer availableRooms;
    private Integer occupiedRooms;
    private Double occupancyRate;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public PropertyResponseDTO() {}
    
    public PropertyResponseDTO(Long id, String propertyName, String propertyAddress, 
                              String propertyDescription, Integer noOfRooms, String propertyType, 
                              String propertyLocation, String propertyStatus, Double pricePerRoom) {
        this.id = id;
        this.propertyName = propertyName;
        this.propertyAddress = propertyAddress;
        this.propertyDescription = propertyDescription;
        this.noOfRooms = noOfRooms;
        this.propertyType = propertyType;
        this.propertyLocation = propertyLocation;
        this.propertyStatus = propertyStatus;
        this.pricePerRoom = pricePerRoom;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public String getPropertyStatus() {
        return propertyStatus;
    }
    
    public void setPropertyStatus(String propertyStatus) {
        this.propertyStatus = propertyStatus;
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
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public List<RoomResponseDTO> getRooms() {
        return rooms;
    }
    
    public void setRooms(List<RoomResponseDTO> rooms) {
        this.rooms = rooms;
    }
    
    public Integer getTotalRooms() {
        return totalRooms;
    }
    
    public void setTotalRooms(Integer totalRooms) {
        this.totalRooms = totalRooms;
    }
    
    public Integer getAvailableRooms() {
        return availableRooms;
    }
    
    public void setAvailableRooms(Integer availableRooms) {
        this.availableRooms = availableRooms;
    }
    
    public Integer getOccupiedRooms() {
        return occupiedRooms;
    }
    
    public void setOccupiedRooms(Integer occupiedRooms) {
        this.occupiedRooms = occupiedRooms;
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
    
    @Override
    public String toString() {
        return "PropertyResponseDTO{" +
                "id=" + id +
                ", propertyName='" + propertyName + '\'' +
                ", propertyAddress='" + propertyAddress + '\'' +
                ", noOfRooms=" + noOfRooms +
                ", propertyType='" + propertyType + '\'' +
                ", propertyLocation='" + propertyLocation + '\'' +
                ", propertyStatus='" + propertyStatus + '\'' +
                ", pricePerRoom=" + pricePerRoom +
                ", totalRooms=" + totalRooms +
                ", availableRooms=" + availableRooms +
                ", occupiedRooms=" + occupiedRooms +
                '}';
    }
}