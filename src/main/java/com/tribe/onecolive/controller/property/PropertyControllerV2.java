package com.tribe.onecolive.controller.property;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.room.dto.AssignTenantRequest;
import com.tribe.onecolive.model.room.dto.RoomDetailsResponse;
import com.tribe.onecolive.service.room.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
    name = "Property Management V2",
    description = "Enhanced property management endpoints with room-level operations")
@RestController
@RequestMapping("/api/v2/properties")
public class PropertyControllerV2 {

  @Autowired private RoomService roomService;

  @Operation(
      summary = "Get available rooms",
      description = "Retrieve all available rooms for a specific property")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Available rooms retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(
            responseCode = "403",
            description = "Access denied - PROPERTY_OWNER role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/{id}/available-rooms")
  public ResponseEntity<APIResponse<List<RoomDetailsResponse>>> getAvailableRooms(
      @Parameter(description = "Property ID", required = true) @PathVariable Long id) {

    try {
      List<RoomDetailsResponse> availableRooms = roomService.getAvailableRoomsByPropertyAsDTO(id);
      return ResponseEntity.ok(
          new APIResponse<>(true, "Available rooms retrieved successfully", availableRooms));
    } catch (Exception e) {
      return ResponseEntity.internalServerError()
          .body(
              new APIResponse<>(
                  false, "Error retrieving available rooms: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Assign tenant to room",
      description = "Assign a tenant to a specific room in the property")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Tenant assigned successfully"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request data or room at capacity"),
        @ApiResponse(responseCode = "404", description = "Property or room not found"),
        @ApiResponse(
            responseCode = "403",
            description = "Access denied - PROPERTY_OWNER role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PostMapping("/{id}/tenants")
  public ResponseEntity<APIResponse<String>> assignTenantToRoom(
      @Parameter(description = "Property ID", required = true) @PathVariable Long id,
      @Valid @RequestBody AssignTenantRequest request) {

    try {
      // Validate request
      if (request.getTenantId() == null) {
        return ResponseEntity.badRequest()
            .body(new APIResponse<>(false, "Tenant ID is required", null));
      }

      if (request.getRoomId() == null && request.getRoomNumber() == null) {
        return ResponseEntity.badRequest()
            .body(new APIResponse<>(false, "Either room ID or room number is required", null));
      }

      // Assign tenant to room
      boolean success =
          roomService.assignTenantToRoom(
              request.getTenantId(), request.getRoomId(), request.getRoomNumber(), id);

      if (success) {
        return ResponseEntity.ok(
            new APIResponse<>(
                true, "Tenant assigned to room successfully", "Assignment completed"));
      } else {
        return ResponseEntity.badRequest()
            .body(
                new APIResponse<>(
                    false, "Failed to assign tenant - room may be at capacity or not found", null));
      }

    } catch (Exception e) {
      return ResponseEntity.internalServerError()
          .body(new APIResponse<>(false, "Error assigning tenant: " + e.getMessage(), null));
    }
  }
}
