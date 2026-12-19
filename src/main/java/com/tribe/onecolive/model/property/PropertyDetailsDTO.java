package com.tribe.onecolive.model.property;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.model.room.Room;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.hibernate.Hibernate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
    name = "list_property",
    indexes = {
      @Index(name = "idx_property_owner", columnList = "property_owner"),
      @Index(name = "idx_property_status", columnList = "property_status"),
      @Index(name = "idx_property_location", columnList = "property_location"),
      @Index(name = "idx_property_type", columnList = "property_type"),
      @Index(name = "idx_property_owner_email", columnList = "property_owner_email")
    })
public class PropertyDetailsDTO {

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "property_name", nullable = false)
  private String propertyName;

  @Column(name = "property_address", nullable = false)
  private String propertyAddress;

  @Column(name = "property_description")
  private String propertyDescription;

  @Column(name = "no_of_rooms")
  private String noOfRooms;

  @Column(name = "property_type")
  private String propertyType;

  @Column(name = "property_status")
  private String propertyStatus;

  @Column(name = "property_price")
  private String propertyPrice;

  @Column(name = "property_owner")
  private String propertyOwner;

  @Convert(converter = PropertyAmenitiesConverter.class)
  @JdbcTypeCode(SqlTypes.LONGVARCHAR)
  @Column(name = "amenities_data")
  private Map<String, Object> amenities = new LinkedHashMap<>();

  @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
  @JsonManagedReference("property-images")
  private List<PropertyImage> images = new ArrayList<>();

  @Column(name = "property_location")
  private String propertyLocation;

  @Column(name = "property_owner_email", nullable = false)
  private String propertyOwnerEmail;

  @Column(name = "property_owner_mobile", nullable = false)
  private String propertyOwnerMobile;

  @Column(name = "price_per_rooms")
  private String pricePerRooms;

  @Column(name = "bathroom_count")
  private Integer bathroomCount;

  @Column(name = "bed_count")
  private Integer bedCount;

  @Column(name = "built_up_area_sq_ft")
  private Double builtUpAreaSqFt;

  @Column(name = "number_of_floors")
  private Integer numberOfFloors;

  @Column(name = "bhk_type")
  private String bhkType;

  @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JsonManagedReference
  private List<Room> rooms = new ArrayList<>();

  public PropertyDetailsDTO() {}

  public PropertyDetailsDTO(
      String propertyName,
      String propertyAddress,
      String propertyDescription,
      String noOfRooms,
      String propertyType,
      String propertyStatus,
      String propertyPrice,
      String propertyOwner,
      String propertyLocation,
      String propertyOwnerEmail,
      String propertyOwnerMobile,
      String pricePerRooms,
      Integer bathroomCount,
      Integer bedCount,
      Double builtUpAreaSqFt,
      Integer numberOfFloors,
      String bhkType) {
    this.propertyName = propertyName;
    this.propertyAddress = propertyAddress;
    this.propertyDescription = propertyDescription;
    this.noOfRooms = noOfRooms;
    this.propertyType = propertyType;
    this.propertyStatus = propertyStatus;
    this.propertyPrice = propertyPrice;
    this.propertyOwner = propertyOwner;
    this.propertyLocation = propertyLocation;
    this.propertyOwnerEmail = propertyOwnerEmail;
    this.propertyOwnerMobile = propertyOwnerMobile;
    this.pricePerRooms = pricePerRooms;
    this.bathroomCount = bathroomCount;
    this.bedCount = bedCount;
    this.builtUpAreaSqFt = builtUpAreaSqFt;
    this.numberOfFloors = numberOfFloors;
    this.bhkType = bhkType;
  }

  public PropertyDetailsDTO(
      String propertyName,
      String propertyAddress,
      String propertyDescription,
      String noOfRooms,
      String propertyType,
      String propertyStatus,
      String propertyPrice,
      String propertyOwner,
      String propertyLocation,
      String propertyOwnerEmail,
      String propertyOwnerMobile,
      String pricePerRooms) {
    this(
        propertyName,
        propertyAddress,
        propertyDescription,
        noOfRooms,
        propertyType,
        propertyStatus,
        propertyPrice,
        propertyOwner,
        propertyLocation,
        propertyOwnerEmail,
        propertyOwnerMobile,
        pricePerRooms,
        null,
        null,
        null,
        null,
        null);
  }

  // Getters and setters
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

  public String getPropertyStatus() {
    return propertyStatus;
  }

  public void setPropertyStatus(String propertyStatus) {
    this.propertyStatus = propertyStatus;
  }

  public String getPropertyPrice() {
    return propertyPrice != null ? propertyPrice : "0";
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

  public String getBhkType() {
    return bhkType;
  }

  public void setBhkType(String bhkType) {
    this.bhkType = bhkType;
  }

  public Map<String, Object> getAmenities() {
    return amenities == null ? Map.of() : amenities;
  }

  public void setAmenities(Map<String, Object> amenities) {
    this.amenities = amenities == null ? new LinkedHashMap<>() : new LinkedHashMap<>(amenities);
  }

  public List<PropertyImage> getImages() {
    return images;
  }

  public void setImages(List<PropertyImage> images) {
    if (this.images == null) {
      this.images = new ArrayList<>();
    } else {
      this.images.clear();
    }
    if (images != null) {
      for (PropertyImage image : images) {
        if (image != null) {
          this.images.add(image);
          image.setProperty(this);
        }
      }
    }
  }

  public void addImage(PropertyImage image) {
    if (image != null) {
      if (this.images == null) {
        this.images = new ArrayList<>();
      }
      this.images.add(image);
      image.setProperty(this);
    }
  }

  public void removeImage(PropertyImage image) {
    if (image != null && this.images != null) {
      this.images.remove(image);
      image.setProperty(null);
    }
  }

  @Transient
  @JsonProperty("propertyImage")
  public String getPropertyImage() {
    if (images == null || !Hibernate.isInitialized(images) || images.isEmpty()) {
      return "[]";
    }
    List<String> urls =
        images.stream()
            .filter(img -> img != null && img.getId() != null)
            .map(img -> "/api/files/properties/image/" + img.getId())
            .collect(Collectors.toList());
    try {
      return OBJECT_MAPPER.writeValueAsString(urls);
    } catch (Exception e) {
      return "[]";
    }
  }

  @Transient
  @JsonProperty("propertyImage")
  public void setPropertyImage(String propertyImage) {
    // Transient compatibility setter for JSON deserialization; images are stored as BLOBs in PropertyImage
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
    return pricePerRooms == null ? "0" : pricePerRooms;
  }

  public void setPricePerRooms(String pricePerRooms) {
    this.pricePerRooms = pricePerRooms;
  }

  public List<Room> getRooms() {
    return rooms;
  }

  public void setRooms(List<Room> rooms) {
    this.rooms = rooms;
  }

  // Utility methods for room management
  public void addRoom(Room room) {
    rooms.add(room);
    room.setProperty(this);
  }

  public void removeRoom(Room room) {
    rooms.remove(room);
    room.setProperty(null);
  }

  public int getTotalRoomsCount() {
    return rooms.size();
  }

  public long getAvailableRoomsCount() {
    return rooms.stream().filter(Room::isAvailable).count();
  }

  public long getOccupiedRoomsCount() {
    return rooms.stream().filter(room -> !room.isAvailable()).count();
  }
}
