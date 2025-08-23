package com.tribe.onecolive.service.room;

import com.tribe.onecolive.controller.property.PropertyRepository;
import com.tribe.onecolive.exception.RoomOccupancyException;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.room.Room;
import com.tribe.onecolive.model.room.RoomStatus;
import com.tribe.onecolive.model.room.RoomType;
import com.tribe.onecolive.model.room.dto.RoomDetailsResponse;
import com.tribe.onecolive.repository.room.RoomRepository;
import java.util.List;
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
      // Remove rooms (only if they are not occupied)
      int roomsToRemove = currentRoomCount - newRoomCount;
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
      throw new IllegalArgumentException("Room not found with ID: " + roomId);
    }

    Room room = roomOpt.get();

    if (!room.canAccommodateMoreTenants()) {
      throw new RoomOccupancyException(
          "Room is at maximum capacity for " + room.getRoomType().getDisplayName());
    }

    if (room.getTenantIds().contains(tenantId)) {
      throw new IllegalArgumentException("Tenant is already assigned to this room");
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
