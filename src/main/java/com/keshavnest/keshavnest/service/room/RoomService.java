package com.keshavnest.keshavnest.service.room;

import com.keshavnest.keshavnest.controller.property.PropertyRepository;
import com.keshavnest.keshavnest.exception.RoomOccupancyException;
import com.keshavnest.keshavnest.model.property.PropertyDetailsDTO;
import com.keshavnest.keshavnest.model.room.Room;
import com.keshavnest.keshavnest.model.room.RoomStatus;
import com.keshavnest.keshavnest.exception.RoomValidationException;
import com.keshavnest.keshavnest.model.room.RoomType;
import com.keshavnest.keshavnest.model.room.dto.RoomDetailsResponse;
import com.keshavnest.keshavnest.repository.room.RoomRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RoomService {

  @Autowired private RoomRepository roomRepository;

  @Autowired private PropertyRepository propertyRepository;

  /** Create rooms for a property */
  public void createRoomsForProperty(
      Long propertyId, int numberOfRooms, RoomType roomType, Double rentAmount) {
    Optional<PropertyDetailsDTO> propertyOpt = propertyRepository.findById(propertyId);
    if (propertyOpt.isEmpty()) {
      throw new IllegalArgumentException("Property not found with ID: " + propertyId);
    }

    PropertyDetailsDTO property = propertyOpt.get();

    for (int i = 1; i <= numberOfRooms; i++) {
      Room room = new Room();
      room.setRoomNumber(String.valueOf(i));
      room.setProperty(property);
      room.setRoomType(roomType);
      room.setRentAmount(rentAmount);
      room.setStatus(RoomStatus.AVAILABLE);
      room.setCurrentOccupancy(0);
      room.setRoomDescription(roomType.getDisplayName() + " room");

      roomRepository.save(room);
    }
  }

  /** Get all available rooms for a property */
  public List<Room> getAvailableRoomsByProperty(Long propertyId) {
    return roomRepository.findRoomsWithAvailableSpace(propertyId);
  }

  public Room getRoomDetails(Long roomId) {
    return roomRepository.findById(roomId)
        .orElseThrow(() -> new RoomValidationException("Room not found with id: " + roomId));
  }

  public Room updateRoomStatus(Long roomId, RoomStatus status) {
    Room room = getRoomDetails(roomId);
    room.setStatus(status);
    return roomRepository.save(room);
  }

  public List<Room> getRoomsByStatus(RoomStatus status) {
    return roomRepository.findByStatus(status);
  }

  public Map<String, Object> getRoomOccupancyStatistics(Long roomId) {
    Room room = getRoomDetails(roomId);
    Map<String, Object> stats = new HashMap<>();
    stats.put("roomId", roomId);
    stats.put("roomNumber", room.getRoomNumber());
    stats.put("capacity", room.getMaxOccupancy());
    stats.put("currentOccupancy", room.getCurrentOccupancy());
    stats.put("availableSpots", room.getAvailableSpots());
    stats.put("occupancyRate", (double) room.getCurrentOccupancy() / room.getMaxOccupancy() * 100);
    stats.put("status", room.getStatus());
    stats.put("isAvailable", room.canAccommodateMoreTenants());
    return stats;
  }

  public Map<String, Object> bulkUpdateRoomStatus(Long propertyId, RoomStatus status, String roomNumbers) {
    List<Room> roomsToUpdate;
    
    if (roomNumbers != null && !roomNumbers.trim().isEmpty()) {
      // Update specific rooms by room numbers
      String[] roomNumberArray = roomNumbers.split(",");
      roomsToUpdate = new ArrayList<>();
      for (String roomNumber : roomNumberArray) {
        Room room = roomRepository.findByPropertyIdAndRoomNumber(propertyId, roomNumber.trim())
            .orElseThrow(() -> new RuntimeException("Room not found: " + roomNumber.trim()));
        roomsToUpdate.add(room);
      }
    } else {
      // Update all rooms in the property
      roomsToUpdate = roomRepository.findByPropertyId(propertyId);
    }
    
    // Update status for all selected rooms
    for (Room room : roomsToUpdate) {
      room.setStatus(status);
    }
    
    List<Room> updatedRooms = roomRepository.saveAll(roomsToUpdate);
    
    Map<String, Object> result = new HashMap<>();
    result.put("updatedCount", updatedRooms.size());
    result.put("updatedRooms", updatedRooms);
    result.put("newStatus", status);
    
    return result;
  }

  /** Get all available rooms for a property as DTOs */
  public List<RoomDetailsResponse> getAvailableRoomsByPropertyAsDTO(Long propertyId) {
    List<Room> rooms = roomRepository.findRoomsWithAvailableSpace(propertyId);
    return rooms.stream().map(this::convertToRoomDetailsResponse).collect(Collectors.toList());
  }

  /** Get all rooms for a property */
  public List<Room> getRoomsByProperty(Long propertyId) {
    return roomRepository.findByPropertyId(propertyId);
  }

  /** Assign a tenant to a room */
  public Room assignTenantToRoom(Long roomId, Long tenantId) {
    Optional<Room> roomOpt = roomRepository.findById(roomId);
    if (roomOpt.isEmpty()) {
      throw new IllegalArgumentException("Room not found with ID: " + roomId);
    }

    Room room = roomOpt.get();

    if (!room.canAccommodateMoreTenants()) {
      throw new RoomOccupancyException("Room is at maximum capacity");
    }

    if (room.getTenantIds().contains(tenantId)) {
      throw new IllegalArgumentException("Tenant is already assigned to this room");
    }

    room.addTenant(tenantId);
    return roomRepository.save(room);
  }

  /** Remove a tenant from a room */
  public Room removeTenantFromRoom(Long roomId, Long tenantId) {
    Optional<Room> roomOpt = roomRepository.findById(roomId);
    if (roomOpt.isEmpty()) {
      throw new IllegalArgumentException("Room not found with ID: " + roomId);
    }

    Room room = roomOpt.get();
    room.removeTenant(tenantId);
    return roomRepository.save(room);
  }

  /** Find a room by ID */
  public Optional<Room> findRoomById(Long roomId) {
    return roomRepository.findById(roomId);
  }

  /** Update room count for a property */
  public void updateRoomCountForProperty(
      Long propertyId, int newRoomCount, RoomType roomType, Double rentAmount) {
    List<Room> existingRooms = roomRepository.findByPropertyId(propertyId);
    int currentRoomCount = existingRooms.size();

    if (newRoomCount > currentRoomCount) {
      // Add new rooms
      int roomsToAdd = newRoomCount - currentRoomCount;
      for (int i = 1; i <= roomsToAdd; i++) {
        Room room = new Room();
        room.setRoomNumber(String.valueOf(currentRoomCount + i));

        Optional<PropertyDetailsDTO> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isPresent()) {
          room.setProperty(propertyOpt.get());
        }

        room.setRoomType(roomType);
        room.setRentAmount(rentAmount);
        room.setStatus(RoomStatus.AVAILABLE);
        room.setCurrentOccupancy(0);
        room.setRoomDescription(roomType.getDisplayName() + " room");

        roomRepository.save(room);
      }
    } else if (newRoomCount < currentRoomCount) {
      List<Room> roomsToDelete = existingRooms.subList(newRoomCount, currentRoomCount);

      for (Room room : roomsToDelete) {
        if (room.getCurrentOccupancy() > 0) {
          throw new IllegalStateException(
              "Cannot delete room " + room.getRoomNumber() + " as it has tenants assigned");
        }
      }

      // Delete the rooms
      roomRepository.deleteAll(roomsToDelete);
    }
  }

  /** Get room by property ID and room number */
  public Optional<Room> findRoomByPropertyAndRoomNumber(Long propertyId, String roomNumber) {
    return roomRepository.findByPropertyIdAndRoomNumber(propertyId, roomNumber);
  }

  /** Check if a room can accommodate more tenants */
  public boolean canRoomAccommodateMoreTenants(Long roomId) {
    Optional<Room> roomOpt = roomRepository.findById(roomId);
    return roomOpt.map(Room::canAccommodateMoreTenants).orElse(false);
  }

  /** Get available spots in a room */
  public int getAvailableSpotsInRoom(Long roomId) {
    Optional<Room> roomOpt = roomRepository.findById(roomId);
    return roomOpt.map(Room::getAvailableSpots).orElse(0);
  }

  /** Validate room assignment */
  public void validateRoomAssignment(Long roomId, Long tenantId) {
    Optional<Room> roomOpt = roomRepository.findById(roomId);
    if (roomOpt.isEmpty()) {
      throw new RoomValidationException("Room not found with ID: " + roomId);
    }

    Room room = roomOpt.get();

    if (!room.canAccommodateMoreTenants()) {
      throw new RoomOccupancyException(
          "Room is at maximum capacity for " + room.getRoomType().getDisplayName());
    }

    if (room.getTenantIds().contains(tenantId)) {
      throw new RoomValidationException("Tenant is already assigned to this room");
    }
  }

  /** Assign tenant to room with flexible room identification */
  public boolean assignTenantToRoom(
      Long tenantId, Long roomId, String roomNumber, Long propertyId) {
    try {
      Room room = null;

      if (roomId != null) {
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        if (roomOpt.isPresent()) {
          room = roomOpt.get();
        }
      } else if (roomNumber != null && propertyId != null) {
        Optional<Room> roomOpt =
            roomRepository.findByPropertyIdAndRoomNumber(propertyId, roomNumber);
        if (roomOpt.isPresent()) {
          room = roomOpt.get();
        }
      }

      if (room == null) {
        return false;
      }

      validateRoomAssignment(room.getId(), tenantId);
      assignTenantToRoom(room.getId(), tenantId);
      return true;

    } catch (Exception e) {
      return false;
    }
  }

  /** Convert Room entity to RoomDetailsResponse DTO */
  private RoomDetailsResponse convertToRoomDetailsResponse(Room room) {
    return new RoomDetailsResponse(
        room.getId(),
        room.getUniqueRoomId(),
        room.getRoomNumber(),
        room.getStatus(),
        room.getProperty().getId(),
        room.getRentAmount(),
        room.getMaxOccupancy(),
        room.getCurrentOccupancy(),
        room.getRoomType(),
        room.getRoomDescription(),
        room.getTenantIds(),
        room.getAvailableSpots(),
        room.isOccupied(),
        room.canAccommodateMoreTenants());
  }
}
