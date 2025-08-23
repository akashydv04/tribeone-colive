package com.tribe.onecolive.model.room;

import jakarta.persistence.*;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "rooms", indexes = {
    @Index(name = "idx_room_property_id", columnList = "property_id"),
    @Index(name = "idx_room_status", columnList = "status"),
    @Index(name = "idx_room_number", columnList = "roomNumber"),
    @Index(name = "idx_room_unique_id", columnList = "uniqueRoomId")
})
public class Room {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "unique_room_id", nullable = false, unique = true)
    private String uniqueRoomId;
    
    @Column(name = "room_number", nullable = false)
    private String roomNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RoomStatus status;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    @JsonBackReference
    private PropertyDetailsDTO property;
    
    @Column(name = "rent_amount")
    private Double rentAmount;
    
    @Column(name = "max_occupancy")
    private Integer maxOccupancy;
    
    @Column(name = "current_occupancy")
    private Integer currentOccupancy;
    
    @Column(name = "room_type")
    private String roomType;
    
    @Column(name = "room_description")
    private String roomDescription;
    
    // Constructors
    public Room() {
        this.status = RoomStatus.AVAILABLE;
        this.currentOccupancy = 0;
    }
    
    public Room(String roomNumber, PropertyDetailsDTO property, Double rentAmount, Integer maxOccupancy) {
        this();
        this.roomNumber = roomNumber;
        this.property = property;
        this.rentAmount = rentAmount;
        this.maxOccupancy = maxOccupancy;
        this.uniqueRoomId = generateUniqueRoomId(property.getId(), roomNumber);
    }
    
    // Generate unique room ID based on property ID and room number
    private String generateUniqueRoomId(Long propertyId, String roomNumber) {
        return "PROP" + propertyId + "_ROOM" + roomNumber;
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
        if (this.property != null) {
            this.uniqueRoomId = generateUniqueRoomId(this.property.getId(), roomNumber);
        }
    }
    
    public RoomStatus getStatus() {
        return status;
    }
    
    public void setStatus(RoomStatus status) {
        this.status = status;
    }
    
    public PropertyDetailsDTO getProperty() {
        return property;
    }
    
    public void setProperty(PropertyDetailsDTO property) {
        this.property = property;
        if (this.roomNumber != null && property != null) {
            this.uniqueRoomId = generateUniqueRoomId(property.getId(), this.roomNumber);
        }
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
        // Update status based on occupancy
        if (currentOccupancy != null && maxOccupancy != null) {
            if (currentOccupancy >= maxOccupancy) {
                this.status = RoomStatus.OCCUPIED;
            } else if (currentOccupancy > 0) {
                this.status = RoomStatus.PARTIALLY_OCCUPIED;
            } else {
                this.status = RoomStatus.AVAILABLE;
            }
        }
    }
    
    public String getRoomType() {
        return roomType;
    }
    
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }
    
    public String getRoomDescription() {
        return roomDescription;
    }
    
    public void setRoomDescription(String roomDescription) {
        this.roomDescription = roomDescription;
    }
    
    // Utility methods
    public boolean isAvailable() {
        return this.status == RoomStatus.AVAILABLE;
    }
    
    public boolean canAccommodateMoreTenants() {
        return this.currentOccupancy < this.maxOccupancy;
    }
    
    public void incrementOccupancy() {
        if (this.currentOccupancy < this.maxOccupancy) {
            this.currentOccupancy++;
            setCurrentOccupancy(this.currentOccupancy); // This will update status
        }
    }
    
    public void decrementOccupancy() {
        if (this.currentOccupancy > 0) {
            this.currentOccupancy--;
            setCurrentOccupancy(this.currentOccupancy); // This will update status
        }
    }
    
    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", uniqueRoomId='" + uniqueRoomId + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", status=" + status +
                ", rentAmount=" + rentAmount +
                ", maxOccupancy=" + maxOccupancy +
                ", currentOccupancy=" + currentOccupancy +
                '}';
    }
}