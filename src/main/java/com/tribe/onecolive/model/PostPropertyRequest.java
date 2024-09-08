package com.tribe.onecolive.model;

public class PostPropertyRequest {
    private String propertyName;
    private String propertyDescription;
    private String propertyAddress;
    private double propertyPrice;

    // Getters and setters
    public PostPropertyRequest(){}

    public String getPropertyName() {
        return propertyName;
    }
    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }
    public String getPropertyDescription() {
        return propertyDescription;
    }
    public void setPropertyDescription(String propertyDescription) {
        this.propertyDescription = propertyDescription;
    }
    public double getPropertyPrice() {
        return propertyPrice;
    }
    public void setPropertyPrice(double propertyPrice) {
        this.propertyPrice = propertyPrice;
    }

    public String getPropertyAddress() {
        return propertyAddress;
    }
    public void setPropertyAddress(String propertyAddress) {
        this.propertyAddress = propertyAddress;
    }
    
}
