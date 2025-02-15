package com.tribe.onecolive.model.property;

public class PropertyItem {
    private Long propertyId;
    private String propertyName;
    private String propertyAddress;
    private String propertyDescription;
    private String noOfRooms;
    private String propertyType;
    private String pricePerRooms;

    public PropertyItem() {
    }

    public PropertyItem(Long propertyId, String propertyName, String propertyAddress, String propertyDescription, String noOfRooms, String propertyType, String pricePerRooms) {
        this.propertyId = propertyId;
        this.propertyName = propertyName;
        this.propertyAddress = propertyAddress;
        this.propertyDescription = propertyDescription;
        this.noOfRooms = noOfRooms;
        this.propertyType = propertyType;
        this.pricePerRooms = pricePerRooms;
    }

    // Getters and Setters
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
    public String getNoOfRooms() {
        return noOfRooms == null ? "0" : noOfRooms;
    }
    public void setNoOfRooms(String noOfRooms) {
        this.noOfRooms = noOfRooms;
    }
    public String getPropertyType() {
        return propertyType;
    }
    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType;
    }
    public String getPricePerRooms() {
        return pricePerRooms == null ? "0" : pricePerRooms;
    }
    public void setPricePerRooms(String pricePerRooms) {
        this.pricePerRooms = pricePerRooms;
    }

}
