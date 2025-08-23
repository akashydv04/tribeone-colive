package com.tribe.onecolive.controller.property;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.model.room.RoomType;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.room.RoomService;
import com.tribe.onecolive.util.Utils;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PropertyService {

  @Autowired private PropertyRepository propertyRepository;

  @Autowired private UserRepository userRepository;

  @Autowired private RoomService roomService;

  public APIResponse<Object> addProperty(PropertyDetailsRequest request) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);

    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }

    try {
      request.setPropertyOwner(user.getId().toString());
      request.setPropertyOwnerEmail(user.getEmail());
      request.setPropertyOwnerMobile(user.getMobileNumber());

      // convert into json request.getPropertyImage()
      ObjectMapper objectMapper = new ObjectMapper();
      String imagesJson = objectMapper.writeValueAsString(request.getPropertyImage());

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
              imagesJson,
              request.getPropertyLocation(),
              request.getPropertyOwnerEmail(),
              request.getPropertyOwnerMobile(),
              request.getPricePerRooms());

      PropertyDetailsDTO savedProperty = propertyRepository.save(property);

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
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }
    try {
      PropertyDetailsDTO property =
          propertyRepository.findById(request.getPropertyId()).orElse(null);
      if (property == null) {
        return new APIResponse<>(false, "Property not found", null);
      }
      ObjectMapper objectMapper = new ObjectMapper();
      String imagesJson = objectMapper.writeValueAsString(request.getPropertyImage());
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
      property.setPropertyImage(imagesJson);
      property.setPropertyLocation(request.getPropertyLocation());
      property.setPropertyOwnerEmail(request.getPropertyOwnerEmail());
      property.setPropertyOwnerMobile(request.getPropertyOwnerMobile());
      property.setPricePerRooms(request.getPricePerRooms());

      PropertyDetailsDTO savedProperty = propertyRepository.save(property);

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
  public APIResponse<Object> getPropertiesByUserId() {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      return new APIResponse<>(false, "User not found", null);
    }
    try {
      return new APIResponse<>(
          true,
          "Properties fetched successfully",
          propertyRepository.findByPropertyOwner(user.getId().toString()));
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

      return new APIResponse<>(true, "Room " + roomId + " marked as booked successfully", property);
    } catch (Exception e) {
      return new APIResponse<>(false, "Error marking room as booked: " + e.getMessage(), null);
    }
  }
}
