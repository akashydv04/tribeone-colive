package com.tribe.onecolive.controller.property;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.model.property.PropertyType;
import com.tribe.onecolive.model.property.PropertyImage;
import com.tribe.onecolive.model.property.PropertyAmenityCatalog;
import com.tribe.onecolive.model.room.Room;
import com.tribe.onecolive.model.room.RoomStatus;
import com.tribe.onecolive.model.room.RoomType;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.room.RoomRepository;
import com.tribe.onecolive.service.room.RoomService;
import com.tribe.onecolive.util.Utils;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class PropertyService {

  @Autowired private PropertyRepository propertyRepository;

  @Autowired private PropertyImageRepository propertyImageRepository;

  @Autowired private UserRepository userRepository;

  @Autowired private RoomService roomService;

  @Autowired private RoomRepository roomRepository;

  public APIResponse<Object> addProperty(PropertyDetailsRequest request) {
    User user;
    try {
      user = Utils.getCurrentAuthenticatedUser(userRepository);
    } catch (RuntimeException e) {
      return new APIResponse<>(false, e.getMessage(), null);
    }

    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      PropertyAmenityCatalog.validate(request.getAmenities());

      request.setPropertyOwner(user.getId().toString());
      request.setPropertyOwnerEmail(user.getEmail());
      request.setPropertyOwnerMobile(user.getMobileNumber());

       PropertyDetailsDTO property =
          new PropertyDetailsDTO(
              request.getPropertyName(),
              request.getPropertyAddress(),
              request.getPropertyDescription(),
              request.getNoOfRooms(),
              request.getPropertyType(),
              "Available",
              request.getPropertyPrice(),
              request.getPropertyOwner(),
              request.getPropertyLocation(),
              request.getPropertyOwnerEmail(),
              request.getPropertyOwnerMobile(),
              request.getPricePerRooms());
      property.setAmenities(request.getAmenities());

      PropertyDetailsDTO savedProperty = propertyRepository.save(property);

      // Store/link property images as BLOBs in property_images table
      syncPropertyImages(savedProperty, request.getPropertyImage(), user, false);
      initializeImages(savedProperty);

      // Create rooms for the property
      int numberOfRooms = Integer.parseInt(request.getNoOfRooms());
      RoomType roomType =
          request.getDefaultRoomType() != null ? request.getDefaultRoomType() : RoomType.DOUBLE;
      Double rentAmount = Double.parseDouble(request.getPricePerRooms());

      roomService.createRoomsForProperty(
          savedProperty.getId(), numberOfRooms, roomType, rentAmount);

      return new APIResponse<>(true, "Property added successfully with rooms", savedProperty);
    } catch (Exception e) {
      return new APIResponse<>(false, e.getMessage(), null);
    }
  }

  // update properties
  public APIResponse<Object> updateProperty(PropertyDetailsRequest request) {
    User user;
    try {
      user = Utils.getCurrentAuthenticatedUser(userRepository);
    } catch (RuntimeException e) {
      return new APIResponse<>(false, e.getMessage(), null);
    }
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      PropertyAmenityCatalog.validate(request.getAmenities());

      PropertyDetailsDTO property =
          propertyRepository.findById(request.getPropertyId()).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }
      if (property.getPropertyOwner() != null
          && !property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }
      request.setPropertyOwner(user.getId().toString());
      request.setPropertyOwnerEmail(user.getEmail());
      request.setPropertyOwnerMobile(user.getMobileNumber());
      // Check if room count has changed
      int oldRoomCount = Integer.parseInt(property.getNoOfRooms());
      int newRoomCount = Integer.parseInt(request.getNoOfRooms());

      property.setPropertyName(request.getPropertyName());
      property.setPropertyAddress(request.getPropertyAddress());
      property.setPropertyDescription(request.getPropertyDescription());
      property.setNoOfRooms(request.getNoOfRooms());
      property.setPropertyType(request.getPropertyType());
      property.setPropertyStatus(request.getPropertyStatus());
      property.setPropertyPrice(request.getPropertyPrice());
      property.setPropertyOwner(request.getPropertyOwner());
      property.setPropertyLocation(request.getPropertyLocation());
      property.setPropertyOwnerEmail(request.getPropertyOwnerEmail());
      property.setPropertyOwnerMobile(request.getPropertyOwnerMobile());
      property.setPricePerRooms(request.getPricePerRooms());
      property.setBathroomCount(request.getBathroomCount());
      property.setBedCount(request.getBedCount());
      property.setBuiltUpAreaSqFt(request.getBuiltUpAreaSqFt());
      property.setNumberOfFloors(request.getNumberOfFloors());
      property.setBhkType(request.getBhkType() != null ? request.getBhkType().name() : null);
      if (request.getAmenities() != null) {
        property.setAmenities(request.getAmenities());
      }

      if (request.getPropertyImage() != null) {
        syncPropertyImages(property, request.getPropertyImage(), user, true);
      }

      PropertyDetailsDTO savedProperty = propertyRepository.save(property);
      initializeImages(savedProperty);

      // Handle room count changes
      if (oldRoomCount != newRoomCount) {
        RoomType roomType =
            request.getDefaultRoomType() != null ? request.getDefaultRoomType() : RoomType.DOUBLE;
        Double rentAmount = Double.parseDouble(request.getPricePerRooms());
        roomService.updateRoomCountForProperty(
            savedProperty.getId(), newRoomCount, roomType, rentAmount);
      }

      return new APIResponse<>(true, "Property updated successfully", savedProperty);
    } catch (Exception e) {
      return new APIResponse<>(false, e.getMessage(), null);
    }
  }

  // get properties by userid
  @Transactional(readOnly = true)
  public APIResponse<Object> getPropertiesByUserId() {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }
    try {
      List<PropertyDetailsDTO> properties =
          propertyRepository.findByPropertyOwner(user.getId().toString());
      for (PropertyDetailsDTO property : properties) {
        if (property.getImages() != null) {
          property.getImages().size();
        }
      }
      return new APIResponse<>(true, "Properties fetched successfully", properties);
    } catch (Exception e) {
      return new APIResponse<>(false, e.getMessage(), null);
    }
  }

  public int getTotalRoomsCount(String propertyId) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return 0;
    }
    List<PropertyDetailsDTO> list = propertyRepository.findByPropertyOwner(user.getId().toString());

    if (list.size() == 1) {
      return list.get(0).getNoOfRooms() == null ? 0 : Integer.parseInt(list.get(0).getNoOfRooms());
    } else {
      int size = 0;
      for (PropertyDetailsDTO property : list) {
        if (property.getId().toString().equalsIgnoreCase(propertyId)) {
          size += Integer.parseInt(property.getNoOfRooms());
        }
      }
      return size;
    }
  }

  /**
   * Get room rent amount by property ID
   *
   * @param propertyId The property ID
   * @return Room rent amount as Double, or 0.0 if not found
   */
  public Double getRoomRentByPropertyId(String propertyId) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return 0.0;
    }

    List<PropertyDetailsDTO> properties =
        propertyRepository.findByPropertyOwner(user.getId().toString());

    for (PropertyDetailsDTO property : properties) {
      if (property.getId().toString().equalsIgnoreCase(propertyId)) {
        String pricePerRoom = property.getPricePerRooms();
        if (pricePerRoom != null && !pricePerRoom.isEmpty()) {
          try {
            return Double.parseDouble(pricePerRoom);
          } catch (NumberFormatException e) {
            return 0.0;
          }
        }
      }
    }
    return 0.0;
  }

  /**
   * Mark a specific room as booked by updating property status
   *
   * @param propertyId The property ID
   * @param roomId The room ID to mark as booked
   * @return APIResponse indicating success or failure
   */
  public APIResponse<Object> markRoomAsBooked(String propertyId, String roomId) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      PropertyDetailsDTO property =
          propertyRepository.findById(Long.parseLong(propertyId)).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }

      // Check if the property belongs to the current user
      if (!property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }

      // For now, we'll update the property status to indicate a room is booked
      // In a more complex system, you might have a separate rooms table
      property.setPropertyStatus("Partially Booked");
      propertyRepository.save(property);
      initializeImages(property);

      return new APIResponse<>(true, "Room " + roomId + " marked as booked successfully", property);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error marking room as booked: " + e.getMessage(), null);
    }
  }

  /**
   * Get property availability status with detailed room information
   *
   * @param propertyId The property ID
   * @return APIResponse with property availability details
   */
  public APIResponse<Object> getPropertyAvailabilityStatus(Long propertyId) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      PropertyDetailsDTO property = propertyRepository.findById(propertyId).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }

      // Check if the property belongs to the current user
      if (!property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }

      List<Room> rooms = roomRepository.findByPropertyId(propertyId);
      
      Map<String, Object> availabilityData = new HashMap<>();
      availabilityData.put("propertyId", propertyId);
      availabilityData.put("propertyName", property.getPropertyName());
      availabilityData.put("propertyStatus", property.getPropertyStatus());
      availabilityData.put("totalRooms", rooms.size());
      availabilityData.put("availableRooms", rooms.stream().filter(Room::isAvailable).count());
      availabilityData.put("occupiedRooms", rooms.stream().filter(room -> room.getStatus() == RoomStatus.OCCUPIED).count());
      availabilityData.put("partiallyOccupiedRooms", rooms.stream().filter(room -> room.getStatus() == RoomStatus.PARTIALLY_OCCUPIED).count());
      availabilityData.put("maintenanceRooms", rooms.stream().filter(room -> room.getStatus() == RoomStatus.MAINTENANCE).count());
      availabilityData.put("outOfOrderRooms", rooms.stream().filter(room -> room.getStatus() == RoomStatus.OUT_OF_ORDER).count());
      availabilityData.put("occupancyRate", rooms.isEmpty() ? 0.0 : (double) rooms.stream().filter(room -> !room.isAvailable()).count() / rooms.size() * 100);
      
      return new APIResponse<>(true, "Property availability status retrieved successfully", availabilityData);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error retrieving property availability: " + e.getMessage(), null);
    }
  }

  /**
   * Update property status
   *
   * @param propertyId The property ID
   * @param status The new property status
   * @return APIResponse indicating success or failure
   */
  public APIResponse<Object> updatePropertyStatus(Long propertyId, String status) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      PropertyDetailsDTO property = propertyRepository.findById(propertyId).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }

      // Check if the property belongs to the current user
      if (!property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }

      property.setPropertyStatus(status);
      PropertyDetailsDTO updatedProperty = propertyRepository.save(property);
      initializeImages(updatedProperty);

      return new APIResponse<>(true, "Property status updated successfully", updatedProperty);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error updating property status: " + e.getMessage(), null);
    }
  }

  /**
   * Update room status
   *
   * @param propertyId The property ID
   * @param roomId The room ID
   * @param status The new room status
   * @return APIResponse indicating success or failure
   */
  public APIResponse<Object> updateRoomStatus(Long propertyId, Long roomId, RoomStatus status) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      PropertyDetailsDTO property = propertyRepository.findById(propertyId).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }

      // Check if the property belongs to the current user
      if (!property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }

      Optional<Room> roomOpt = roomRepository.findById(roomId);
      if (roomOpt.isEmpty()) {
        return new APIResponse<>(false, "Room not found", null);
      }

      Room room = roomOpt.get();
      if (!room.getProperty().getId().equals(propertyId)) {
        return new APIResponse<>(false, "Room does not belong to the specified property", null);
      }

      room.setStatus(status);
      Room updatedRoom = roomRepository.save(room);

      return new APIResponse<>(true, "Room status updated successfully", updatedRoom);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error updating room status: " + e.getMessage(), null);
    }
  }

  /**
   * Get all rooms for a property
   *
   * @param propertyId The property ID
   * @return APIResponse with list of rooms
   */
  public APIResponse<Object> getRoomsByProperty(Long propertyId) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      PropertyDetailsDTO property = propertyRepository.findById(propertyId).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }

      // Check if the property belongs to the current user
      if (!property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }

      List<Room> rooms = roomRepository.findByPropertyId(propertyId);
      
      List<Map<String, Object>> roomData = rooms.stream().map(room -> {
        Map<String, Object> roomInfo = new HashMap<>();
        roomInfo.put("id", room.getId());
        roomInfo.put("uniqueRoomId", room.getUniqueRoomId());
        roomInfo.put("roomNumber", room.getRoomNumber());
        roomInfo.put("status", room.getStatus());
        roomInfo.put("rentAmount", room.getRentAmount());
        roomInfo.put("maxOccupancy", room.getMaxOccupancy());
        roomInfo.put("currentOccupancy", room.getCurrentOccupancy());
        roomInfo.put("roomType", room.getRoomType());
        roomInfo.put("roomDescription", room.getRoomDescription());
        roomInfo.put("isAvailable", room.isAvailable());
        roomInfo.put("canAccommodateMoreTenants", room.canAccommodateMoreTenants());
        roomInfo.put("availableSpots", room.getAvailableSpots());
        roomInfo.put("tenantIds", room.getTenantIds());
        return roomInfo;
      }).collect(Collectors.toList());

      return new APIResponse<>(true, "Rooms retrieved successfully", roomData);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error retrieving rooms: " + e.getMessage(), null);
    }
  }

  /**
   * Get comprehensive property dashboard
   *
   * @param propertyId The property ID
   * @return APIResponse with property dashboard data
   */
  public APIResponse<Object> getPropertyDashboard(Long propertyId) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      PropertyDetailsDTO property = propertyRepository.findById(propertyId).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }

      // Check if the property belongs to the current user
      if (!property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }

      List<Room> rooms = roomRepository.findByPropertyId(propertyId);
      
      Map<String, Object> dashboard = new HashMap<>();
      
      // Property basic info
      dashboard.put("propertyId", propertyId);
      dashboard.put("propertyName", property.getPropertyName());
      dashboard.put("propertyAddress", property.getPropertyAddress());
      dashboard.put("propertyStatus", property.getPropertyStatus());
      dashboard.put("propertyType", property.getPropertyType());
      
      // Room statistics
      Map<String, Object> roomStats = new HashMap<>();
      roomStats.put("totalRooms", rooms.size());
      roomStats.put("availableRooms", rooms.stream().filter(Room::isAvailable).count());
      roomStats.put("occupiedRooms", rooms.stream().filter(room -> room.getStatus() == RoomStatus.OCCUPIED).count());
      roomStats.put("partiallyOccupiedRooms", rooms.stream().filter(room -> room.getStatus() == RoomStatus.PARTIALLY_OCCUPIED).count());
      roomStats.put("maintenanceRooms", rooms.stream().filter(room -> room.getStatus() == RoomStatus.MAINTENANCE).count());
      roomStats.put("outOfOrderRooms", rooms.stream().filter(room -> room.getStatus() == RoomStatus.OUT_OF_ORDER).count());
      dashboard.put("roomStatistics", roomStats);
      
      // Occupancy metrics
      Map<String, Object> occupancyMetrics = new HashMap<>();
      int totalCapacity = rooms.stream().mapToInt(Room::getMaxOccupancy).sum();
      int currentOccupancy = rooms.stream().mapToInt(Room::getCurrentOccupancy).sum();
      occupancyMetrics.put("totalCapacity", totalCapacity);
      occupancyMetrics.put("currentOccupancy", currentOccupancy);
      occupancyMetrics.put("occupancyRate", totalCapacity > 0 ? (double) currentOccupancy / totalCapacity * 100 : 0.0);
      occupancyMetrics.put("availableSpots", totalCapacity - currentOccupancy);
      dashboard.put("occupancyMetrics", occupancyMetrics);
      
      // Revenue metrics
      Map<String, Object> revenueMetrics = new HashMap<>();
      double totalPotentialRevenue = rooms.stream().mapToDouble(room -> room.getRentAmount() * room.getMaxOccupancy()).sum();
      double currentRevenue = rooms.stream().mapToDouble(room -> room.getRentAmount() * room.getCurrentOccupancy()).sum();
      revenueMetrics.put("totalPotentialRevenue", totalPotentialRevenue);
      revenueMetrics.put("currentRevenue", currentRevenue);
      revenueMetrics.put("revenueEfficiency", totalPotentialRevenue > 0 ? currentRevenue / totalPotentialRevenue * 100 : 0.0);
      dashboard.put("revenueMetrics", revenueMetrics);
      
      return new APIResponse<>(true, "Property dashboard retrieved successfully", dashboard);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error retrieving property dashboard: " + e.getMessage(), null);
    }
  }

  private void initializeImages(PropertyDetailsDTO property) {
    if (property == null || property.getId() == null || propertyImageRepository == null) {
      return;
    }
    try {
      property.setImages(propertyImageRepository.findByPropertyId(property.getId()));
    } catch (Exception ignored) {
      // Keep the entity usable if image metadata cannot be loaded.
    }
  }

  private void syncPropertyImages(
      PropertyDetailsDTO property,
      List<String> imageValues,
      User user,
      boolean replaceExisting) {
    if (property == null || propertyImageRepository == null || imageValues == null) {
      return;
    }

    List<PropertyImage> existing = propertyImageRepository.findByPropertyId(property.getId());
    Set<Long> retainedIds = new HashSet<>();

    for (String value : imageValues) {
      if (value == null || value.isBlank()) {
        continue;
      }
      String imageValue = value.trim();
      if (imageValue.equals("[]")) {
        continue;
      }

      if (imageValue.contains("/api/files/properties/image/")) {
        String idText =
            imageValue.substring(imageValue.lastIndexOf("/") + 1).replaceAll("[^0-9]", "");
        if (!idText.isEmpty()) {
          try {
            Long imageId = Long.parseLong(idText);
            Optional<PropertyImage> existingImage = propertyImageRepository.findById(imageId);
            if (existingImage.isPresent()
                && (existingImage.get().getProperty() == null
                    || Objects.equals(existingImage.get().getProperty().getId(), property.getId()))) {
              PropertyImage image = existingImage.get();
              image.setProperty(property);
              if (image.getUserId() == null) {
                image.setUserId(user.getId());
              }
              propertyImageRepository.save(image);
              property.addImage(image);
              retainedIds.add(imageId);
            }
          } catch (NumberFormatException ignored) {
            // Ignore malformed image URLs.
          }
        }
        continue;
      }

      String encodedData = imageValue;
      String contentType = "application/octet-stream";
      if (imageValue.startsWith("data:")) {
        int commaIndex = imageValue.indexOf(',');
        if (commaIndex < 0) {
          continue;
        }
        String metadata = imageValue.substring(5, commaIndex);
        encodedData = imageValue.substring(commaIndex + 1);
        if (metadata.contains(";")) {
          contentType = metadata.substring(0, metadata.indexOf(';'));
        } else if (!metadata.isBlank()) {
          contentType = metadata;
        }
      }

      try {
        byte[] imageData = Base64.getDecoder().decode(encodedData);
        if (imageData.length == 0) {
          continue;
        }
        PropertyImage image =
            new PropertyImage(imageData, contentType, property, user.getId());
        PropertyImage savedImage = propertyImageRepository.save(image);
        property.addImage(savedImage);
      } catch (IllegalArgumentException ignored) {
        // Ignore values that are not image URLs or base64-encoded image data.
      }
    }

    if (replaceExisting) {
      for (PropertyImage image : existing) {
        if (image != null
            && image.getId() != null
            && !retainedIds.contains(image.getId())) {
          property.removeImage(image);
          propertyImageRepository.delete(image);
        }
      }
    }
  }

  public APIResponse<Object> uploadPropertyImages(Long propertyId, List<MultipartFile> files) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }
    if (propertyImageRepository == null) {
      return new APIResponse<>(false, "Property image repository unavailable", null);
    }

    try {
      PropertyDetailsDTO property = propertyRepository.findById(propertyId).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }
      if (property.getPropertyOwner() != null
          && !property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }
      if (files == null || files.isEmpty()) {
        return new APIResponse<>(false, "No image files provided", null);
      }

      List<PropertyImage> savedImages = new ArrayList<>();
      for (MultipartFile file : files) {
        if (file == null || file.isEmpty()) {
          continue;
        }
        byte[] imageBytes = file.getBytes();
        if (imageBytes.length == 0) {
          continue;
        }
        String contentType = file.getContentType();
        if (contentType == null
            || contentType.isBlank()
            || MediaType.APPLICATION_OCTET_STREAM_VALUE.equalsIgnoreCase(contentType)) {
          contentType = Utils.detectImageContentType(imageBytes);
        }
        PropertyImage propertyImage =
            new PropertyImage(imageBytes, contentType, property, user.getId());
        PropertyImage savedImage = propertyImageRepository.save(propertyImage);
        property.addImage(savedImage);
        savedImages.add(savedImage);
      }

      if (savedImages.isEmpty()) {
        return new APIResponse<>(false, "No valid image files provided", null);
      }

      return new APIResponse<>(true, "Property images uploaded successfully", savedImages);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error uploading property images: " + e.getMessage(), null);
    }
  }

  @Transactional(readOnly = true)
  public APIResponse<Object> getPropertyImages(Long propertyId) {
    if (propertyImageRepository == null) {
      return new APIResponse<>(false, "Property image repository unavailable", null);
    }
    try {
      Optional<PropertyDetailsDTO> propertyOpt = propertyRepository.findById(propertyId);
      if (propertyOpt.isEmpty()) {
        return new APIResponse<>(false, "Property not found", null);
      }
      List<PropertyImage> images = propertyImageRepository.findByPropertyId(propertyId);
      return new APIResponse<>(true, "Property images retrieved successfully", images);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error retrieving property images: " + e.getMessage(), null);
    }
  }

  public APIResponse<Object> deletePropertyImage(Long propertyId, Long imageId) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }
    if (propertyImageRepository == null) {
      return new APIResponse<>(false, "Property image repository unavailable", null);
    }

    try {
      PropertyDetailsDTO property = propertyRepository.findById(propertyId).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }
      if (property.getPropertyOwner() != null
          && !property.getPropertyOwner().equals(user.getId().toString())) {
        return new APIResponse<>(false, "Unauthorized access to property", null);
      }

      Optional<PropertyImage> imageOpt = propertyImageRepository.findById(imageId);
      if (imageOpt.isEmpty()) {
        return new APIResponse<>(false, "Image not found", null);
      }

      PropertyImage image = imageOpt.get();
      if (image.getProperty() == null || !Objects.equals(image.getProperty().getId(), propertyId)) {
        return new APIResponse<>(false, "Image does not belong to the specified property", null);
      }

      property.removeImage(image);
      propertyImageRepository.delete(image);
      return new APIResponse<>(true, "Property image deleted successfully", null);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error deleting property image: " + e.getMessage(), null);
    }
  }
}

