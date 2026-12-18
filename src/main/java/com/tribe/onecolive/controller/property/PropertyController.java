package com.tribe.onecolive.controller.property;

import com.tribe.onecolive.exception.PropertyValidationException;
import com.tribe.onecolive.exception.RoomValidationException;
import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.model.property.PropertyAmenityCatalog;
import com.tribe.onecolive.model.property.PropertyAmenityOption;
import com.tribe.onecolive.model.room.RoomStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Property Management", description = "Property management and operations endpoints")
@RestController
@RequestMapping("/api/property")
@io.swagger.v3.oas.annotations.Hidden
public class PropertyController {

  @Autowired 
  private PropertyService propertyService;

  @Operation(summary = "List property amenities", description = "Return the supported amenities and their value types")
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @GetMapping("/amenities")
  public ResponseEntity<APIResponse<List<PropertyAmenityOption>>> getPropertyAmenities() {
    return ResponseEntity.ok(
        new APIResponse<>(
            true, "Property amenities retrieved successfully", PropertyAmenityCatalog.getOptions()));
  }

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

    APIResponse<Object> result;
    try {
      result = propertyService.addProperty(request);
    } catch (IllegalArgumentException e) {
      return invalidAmenities(e);
    }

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
    APIResponse<Object> result;
    try {
      result = propertyService.updateProperty(request);
    } catch (IllegalArgumentException e) {
      return invalidAmenities(e);
    }
    if (result == null) {
      return ResponseEntity.internalServerError()
          .body(new APIResponse<>(false, "Internal Server Error", null));
    }
    return ResponseEntity.ok(result);
  }

  @Operation(summary = "Update property by ID", description = "Update existing property details by ID")
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PutMapping("/update/{propertyId}")
  public ResponseEntity<APIResponse<Object>> updatePropertyById(
      @PathVariable Long propertyId, @RequestBody PropertyDetailsRequest request) {
    if (request == null) {
      return ResponseEntity.ok(new APIResponse<>(false, "Bad Request", null));
    }
    request.setPropertyId(propertyId);
    APIResponse<Object> result;
    try {
      result = propertyService.updateProperty(request);
    } catch (IllegalArgumentException e) {
      return invalidAmenities(e);
    }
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

  @Operation(
      summary = "Upload property images",
      description = "Upload one or more images as BLOBs for a property")
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @PostMapping(value = "/{propertyId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<APIResponse<Object>> uploadPropertyImages(
      @PathVariable Long propertyId,
      @RequestParam(value = "files", required = false) List<MultipartFile> files,
      @RequestParam(value = "file", required = false) MultipartFile file) {
    List<MultipartFile> allFiles = new ArrayList<>();
    if (files != null) {
      allFiles.addAll(files);
    }
    if (file != null) {
      allFiles.add(file);
    }
    APIResponse<Object> result = propertyService.uploadPropertyImages(propertyId, allFiles);
    if (result == null) {
      return ResponseEntity.internalServerError()
          .body(new APIResponse<>(false, "Internal Server Error", null));
    }
    return ResponseEntity.ok(result);
  }

  @Operation(
      summary = "Get property images",
      description = "Retrieve all image metadata and URLs for a property")
  @GetMapping("/{propertyId}/images")
  public ResponseEntity<APIResponse<Object>> getPropertyImages(@PathVariable Long propertyId) {
    APIResponse<Object> result = propertyService.getPropertyImages(propertyId);
    if (result == null) {
      return ResponseEntity.internalServerError()
          .body(new APIResponse<>(false, "Internal Server Error", null));
    }
    return ResponseEntity.ok(result);
  }

  @Operation(
      summary = "Delete property image",
      description = "Delete a specific BLOB image from a property")
  @PreAuthorize("hasRole('PROPERTY_OWNER')")
  @DeleteMapping("/{propertyId}/images/{imageId}")
  public ResponseEntity<APIResponse<Object>> deletePropertyImage(
      @PathVariable Long propertyId, @PathVariable Long imageId) {
    APIResponse<Object> result = propertyService.deletePropertyImage(propertyId, imageId);
    if (result == null) {
      return ResponseEntity.internalServerError()
          .body(new APIResponse<>(false, "Internal Server Error", null));
    }
    return ResponseEntity.ok(result);
  }

  private ResponseEntity<APIResponse<Object>> invalidAmenities(IllegalArgumentException exception) {
    return ResponseEntity.badRequest()
        .body(new APIResponse<>(false, exception.getMessage(), null));
  }
}
