package com.keshavnest.keshavnest.controller.property;

import com.keshavnest.keshavnest.exception.PropertyValidationException;
import com.keshavnest.keshavnest.exception.RoomValidationException;
import com.keshavnest.keshavnest.model.APIResponse;
import com.keshavnest.keshavnest.model.property.PropertyDetailsRequest;
import com.keshavnest.keshavnest.model.room.RoomStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Component("propertyControllerLegacy")
@Tag(name = "Property Management", description = "Property management and operations endpoints")
@RestController
@RequestMapping("/api/property")
@io.swagger.v3.oas.annotations.Hidden
public class PropertyController {

  @Autowired 
  private PropertyService propertyService;

  @Operation(summary = "Add property", description = "Add a new property to the system")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Property added successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid property data"),
        @ApiResponse(
            responseCode = "403",
            description = "Access denied - PROPERTY_OWNER role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PostMapping("/addProperty")
  public ResponseEntity<APIResponse<Object>> postMethodName(
      @RequestBody PropertyDetailsRequest request) {
    if (request == null) {
      return ResponseEntity.ok(new APIResponse<>(false, "Bad Request", null));
    }

    APIResponse<Object> result = propertyService.addProperty(request);

    if (result == null) {
      return ResponseEntity.internalServerError()
          .body(new APIResponse<>(false, "Internal Server Error", null));
    }

    return ResponseEntity.ok(result);
  }

  @Operation(summary = "Update property", description = "Update existing property details")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Property updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid property data"),
        @ApiResponse(
            responseCode = "403",
            description = "Access denied - PROPERTY_OWNER role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PostMapping("/updateProperty")
  public ResponseEntity<APIResponse<Object>> updateProperty(
      @RequestBody PropertyDetailsRequest request) {
    if (request == null) {
      return ResponseEntity.ok(new APIResponse<>(false, "Bad Request", null));
    }
    APIResponse<Object> result = propertyService.updateProperty(request);
    if (result == null) {
      return ResponseEntity.internalServerError()
          .body(new APIResponse<>(false, "Internal Server Error", null));
    }
    return ResponseEntity.ok(result);
  }

  // get properties by user id
  @Operation(
      summary = "Get properties by user",
      description = "Retrieve all properties owned by the current user")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Properties retrieved successfully"),
        @ApiResponse(
            responseCode = "403",
            description = "Access denied - PROPERTY_OWNER role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/getPropertiesByUserId")
  public ResponseEntity<APIResponse<Object>> getPropertiesByUserId() {
    APIResponse<Object> result = propertyService.getPropertiesByUserId();
    if (result == null) {
      return ResponseEntity.internalServerError()
          .body(new APIResponse<>(false, "Internal Server Error", null));
    }
    return ResponseEntity.ok(result);
  }

  @Operation(
      summary = "Get property availability status",
      description = "Get detailed availability information for a specific property")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Property availability retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/availability/{propertyId}")
  public ResponseEntity<APIResponse<Object>> getPropertyAvailability(@PathVariable Long propertyId) {
    try {
      APIResponse<Object> result = propertyService.getPropertyAvailabilityStatus(propertyId);
      return ResponseEntity.ok(result);
    } catch (PropertyValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new APIResponse<>(false, "Property validation error: " + e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving property availability: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Update property status",
      description = "Update the overall status of a property (Available, Fully Booked, Maintenance)")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Property status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PutMapping("/status/{propertyId}")
  public ResponseEntity<APIResponse<Object>> updatePropertyStatus(
      @PathVariable Long propertyId, @RequestParam String status) {
    try {
      APIResponse<Object> result = propertyService.updatePropertyStatus(propertyId, status);
      return ResponseEntity.ok(result);
    } catch (PropertyValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new APIResponse<>(false, "Property validation error: " + e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error updating property status: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Update room status",
      description = "Update the status of a specific room (Available, Occupied, Maintenance, Out of Order)")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Room status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Room not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PutMapping("/room-status/{propertyId}/{roomId}")
  public ResponseEntity<APIResponse<Object>> updateRoomStatus(
      @PathVariable Long propertyId, @PathVariable Long roomId, @RequestParam RoomStatus status) {
    try {
      APIResponse<Object> result = propertyService.updateRoomStatus(propertyId, roomId, status);
      return ResponseEntity.ok(result);
    } catch (RoomValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new APIResponse<>(false, "Room validation error: " + e.getMessage(), null));
    } catch (PropertyValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new APIResponse<>(false, "Property validation error: " + e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error updating room status: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Get rooms by property",
      description = "Get all rooms for a specific property with their current status")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Rooms retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/rooms/{propertyId}")
  public ResponseEntity<APIResponse<Object>> getRoomsByProperty(@PathVariable Long propertyId) {
    try {
      APIResponse<Object> result = propertyService.getRoomsByProperty(propertyId);
      return ResponseEntity.ok(result);
    } catch (PropertyValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new APIResponse<>(false, "Property validation error: " + e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving rooms: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Get property dashboard",
      description = "Get comprehensive property dashboard with availability, occupancy, and revenue metrics")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Property dashboard retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Property not found"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required")
      })
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/dashboard/{propertyId}")
  public ResponseEntity<APIResponse<Object>> getPropertyDashboard(@PathVariable Long propertyId) {
    try {
      APIResponse<Object> result = propertyService.getPropertyDashboard(propertyId);
      return ResponseEntity.ok(result);
    } catch (PropertyValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(new APIResponse<>(false, "Property validation error: " + e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving property dashboard: " + e.getMessage(), null));
    }
  }
}
