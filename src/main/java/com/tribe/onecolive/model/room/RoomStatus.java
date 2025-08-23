package com.tribe.onecolive.model.room;

public enum RoomStatus {
    AVAILABLE("Available"),
    PARTIALLY_OCCUPIED("Partially Occupied"),
    OCCUPIED("Occupied"),
    MAINTENANCE("Under Maintenance"),
    OUT_OF_ORDER("Out of Order");
    
    private final String displayName;
    
    RoomStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}