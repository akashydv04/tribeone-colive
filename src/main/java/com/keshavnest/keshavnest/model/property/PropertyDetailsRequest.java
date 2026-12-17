package com.keshavnest.keshavnest.model.property;

import com.keshavnest.keshavnest.model.room.RoomType;
import java.util.List;

public class PropertyDetailsRequest {
  private Long propertyId;
  private String propertyName;
  private String propertyAddress;
  private String propertyDescription;
  private String noOfRooms;
  private String propertyType;
  private String propertyStatus;
  private String propertyPrice;
  private String propertyOwner;
  private List<String> propertyImage;
  private String propertyLocation;
  private String propertyOwnerEmail;
  private String propertyOwnerMobile;
  private String pricePerRooms;
  private RoomType defaultRoomType; // Default room type for all rooms in this property
  private List<RoomType>
      roomTypes; // Optional: specific room types if different rooms have different types

  public PropertyDetailsRequest() {}

  public PropertyDetailsRequest(
      String propertyName,
      String propertyAddress,
      String propertyDescription,
      String noOfRooms,
      String propertyType,
      String propertyStatus,
      String propertyPrice,
      String propertyOwner,
      List<String> propertyImage,
      String propertyLocation,
      String propertyOwnerEmail,
      String propertyOwnerMobile,
      String pricePerRooms) {
    this.propertyName = propertyName;
    this.propertyAddress = propertyAddress;
    this.propertyDescription = propertyDescription;
    this.noOfRooms = noOfRooms;
    this.propertyType = propertyType;
    this.propertyStatus = propertyStatus;
    this.propertyPrice = propertyPrice;
    this.propertyOwner = propertyOwner;
    this.propertyImage = propertyImage;
    this.propertyLocation = propertyLocation;
    this.propertyOwnerEmail = propertyOwnerEmail;
    this.propertyOwnerMobile = propertyOwnerMobile;
    this.pricePerRooms = pricePerRooms;
    this.defaultRoomType = RoomType.DOUBLE; // Default to DOUBLE sharing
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
    return noOfRooms;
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

  public String getPropertyStatus() {
    return propertyStatus;
  }

  public void setPropertyStatus(String propertyStatus) {
    this.propertyStatus = propertyStatus;
  }

  public String getPropertyPrice() {
    return propertyPrice;
  }

  public void setPropertyPrice(String propertyPrice) {
    this.propertyPrice = propertyPrice;
  }

  public String getPropertyOwner() {
    return propertyOwner;
  }

  public void setPropertyOwner(String propertyOwner) {
    this.propertyOwner = propertyOwner;
  }

  public List<String> getPropertyImage() {
    return propertyImage;
  }

  public void setPropertyImage(List<String> propertyImage) {
    this.propertyImage = propertyImage;
  }

  public String getPropertyLocation() {
    return propertyLocation;
  }

  public void setPropertyLocation(String propertyLocation) {
    this.propertyLocation = propertyLocation;
  }

  public String getPropertyOwnerEmail() {
    return propertyOwnerEmail;
  }

  public void setPropertyOwnerEmail(String propertyOwnerEmail) {
    this.propertyOwnerEmail = propertyOwnerEmail;
  }

  public String getPropertyOwnerMobile() {
    return propertyOwnerMobile;
  }

  public void setPropertyOwnerMobile(String propertyOwnerMobile) {
    this.propertyOwnerMobile = propertyOwnerMobile;
  }

  public String getPricePerRooms() {
    return pricePerRooms;
  }

  public void setPricePerRooms(String pricePerRooms) {
    this.pricePerRooms = pricePerRooms;
  }

  public RoomType getDefaultRoomType() {
    return defaultRoomType;
  }

  public void setDefaultRoomType(RoomType defaultRoomType) {
    this.defaultRoomType = defaultRoomType;
  }

  public List<RoomType> getRoomTypes() {
    return roomTypes;
  }

  public void setRoomTypes(List<RoomType> roomTypes) {
    this.roomTypes = roomTypes;
  }
}
