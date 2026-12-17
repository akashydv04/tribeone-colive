package com.keshavnest.keshavnest.controller.room;

import com.keshavnest.keshavnest.exception.RoomValidationException;
import com.keshavnest.keshavnest.exception.RoomOccupancyException;
import com.keshavnest.keshavnest.model.APIResponse;
import com.keshavnest.keshavnest.model.room.RoomStatus;
import com.keshavnest.keshavnest.service.room.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Room Management", description = "Room status and availability management endpoints")
@RestController
@RequestMapping("/api/room")
public class RoomController {

  @Autowired private RoomService roomService;

  @Operation(
      summary = "Get room details",
      description = "Get detailed information about a specific room")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Room details retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Room not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/{roomId}")
  public ResponseEntity<APIResponse<Object>> getRoomDetails(@PathVariable Long roomId) {
    try {
      var roomDetails = roomService.getRoomDetails(roomId);
      return ResponseEntity.ok(new APIResponse<>(true, "Room details retrieved successfully", roomDetails));
    } catch (RoomValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new APIResponse<>(false, "Room validation error: " + e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving room details: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Update room status",
      description = "Update the status of a specific room")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Room status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Room not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PutMapping("/{roomId}/status")
  public ResponseEntity<APIResponse<Object>> updateRoomStatus(
      @PathVariable Long roomId, @RequestParam RoomStatus status) {
    try {
      var updatedRoom = roomService.updateRoomStatus(roomId, status);
      return ResponseEntity.ok(new APIResponse<>(true, "Room status updated successfully", updatedRoom));
    } catch (RoomValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new APIResponse<>(false, "Room validation error: " + e.getMessage(), null));
    } catch (RoomOccupancyException e) {
      return ResponseEntity.status(HttpStatus.CONFLICT)
          .body(new APIResponse<>(false, "Room occupancy error: " + e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error updating room status: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Get available rooms by property",
      description = "Get all available rooms for a specific property")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Available rooms retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/available/{propertyId}")
  public ResponseEntity<APIResponse<Object>> getAvailableRoomsByProperty(@PathVariable Long propertyId) {
    try {
      var availableRooms = roomService.getAvailableRoomsByProperty(propertyId);
      return ResponseEntity.ok(new APIResponse<>(true, "Available rooms retrieved successfully", availableRooms));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving available rooms: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Get rooms by status",
      description = "Get all rooms with a specific status")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Rooms retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/status/{status}")
  public ResponseEntity<APIResponse<Object>> getRoomsByStatus(@PathVariable RoomStatus status) {
    try {
      var rooms = roomService.getRoomsByStatus(status);
      return ResponseEntity.ok(new APIResponse<>(true, "Rooms retrieved successfully", rooms));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving rooms: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Get room occupancy statistics",
      description = "Get occupancy statistics for a specific room")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Room occupancy statistics retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Room not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/{roomId}/occupancy")
  public ResponseEntity<APIResponse<Object>> getRoomOccupancyStats(@PathVariable Long roomId) {
    try {
      var occupancyStats = roomService.getRoomOccupancyStatistics(roomId);
      return ResponseEntity.ok(new APIResponse<>(true, "Room occupancy statistics retrieved successfully", occupancyStats));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving room occupancy statistics: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Bulk update room status",
      description = "Update status for multiple rooms at once")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Room statuses updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PutMapping("/bulk-status-update")
  public ResponseEntity<APIResponse<Object>> bulkUpdateRoomStatus(
      @RequestParam Long propertyId, 
      @RequestParam RoomStatus status,
      @RequestParam(required = false) String roomNumbers) {
    try {
      var result = roomService.bulkUpdateRoomStatus(propertyId, status, roomNumbers);
      return ResponseEntity.ok(new APIResponse<>(true, "Room statuses updated successfully", result));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error updating room statuses: " + e.getMessage(), null));
    }
  }
}