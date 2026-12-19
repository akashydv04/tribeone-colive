package com.tribe.onecolive.model.property;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.tribe.onecolive.model.room.RoomType;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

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
  private Map<String, Object> amenities;

  @JsonDeserialize(using = FlexibleStringListDeserializer.class)
  private List<String> propertyImage;
  private String propertyLocation;
  private String propertyOwnerEmail;
  private String propertyOwnerMobile;
  private String pricePerRooms;
  private RoomType defaultRoomType; // Default room type for all rooms in this property
  private List<RoomType>
      roomTypes; // Optional: specific room types if different rooms have different types
  private Integer bathroomCount;
  private Integer bedCount;
  private Double builtUpAreaSqFt;
  private Integer numberOfFloors;
  private PropertyType bhkType;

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
      String pricePerRooms,
      Integer bathroomCount,
      Integer bedCount,
      Double builtUpAreaSqFt,
      Integer numberOfFloors,
      PropertyType bhkType) {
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
    this.bathroomCount = bathroomCount;
    this.bedCount = bedCount;
    this.builtUpAreaSqFt = builtUpAreaSqFt;
    this.numberOfFloors = numberOfFloors;
    this.bhkType = bhkType;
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

  public Map<String, Object> getAmenities() {
    return amenities;
  }

  public void setAmenities(Map<String, Object> amenities) {
    this.amenities = amenities;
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

  public Integer getBathroomCount() {
    return bathroomCount;
  }

  public void setBathroomCount(Integer bathroomCount) {
    this.bathroomCount = bathroomCount;
  }

  public Integer getBedCount() {
    return bedCount;
  }

  public void setBedCount(Integer bedCount) {
    this.bedCount = bedCount;
  }

  public Double getBuiltUpAreaSqFt() {
    return builtUpAreaSqFt;
  }

  public void setBuiltUpAreaSqFt(Double builtUpAreaSqFt) {
    this.builtUpAreaSqFt = builtUpAreaSqFt;
  }

  public Integer getNumberOfFloors() {
    return numberOfFloors;
  }

  public void setNumberOfFloors(Integer numberOfFloors) {
    this.numberOfFloors = numberOfFloors;
  }

  public PropertyType getBhkType() {
    return bhkType;
  }

  public void setBhkType(PropertyType bhkType) {
    this.bhkType = bhkType;
  }

  public static class FlexibleStringListDeserializer extends JsonDeserializer<List<String>> {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public List<String> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
      JsonToken token = p.currentToken();
      if (token == JsonToken.VALUE_NULL) {
        return null;
      }
      if (token == JsonToken.START_ARRAY) {
        List<String> result = new ArrayList<>();
        while (p.nextToken() != JsonToken.END_ARRAY) {
          if (p.currentToken() != JsonToken.VALUE_NULL) {
            result.add(p.getValueAsString());
          }
        }
        return result;
      }
      if (token == JsonToken.VALUE_STRING) {
        String text = p.getValueAsString();
        if (text == null || text.isBlank()) {
          return Collections.emptyList();
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
          try {
            return MAPPER.readValue(trimmed, new TypeReference<List<String>>() {});
          } catch (Exception ignored) {
            // Fall through to single-element list
          }
        }
        return Collections.singletonList(trimmed);
      }
      return Collections.emptyList();
    }
  }
}
