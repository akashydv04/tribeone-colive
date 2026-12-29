package com.tribe.onecolive.controller.tenant;

import com.tribe.onecolive.exception.TenantValidationException;
import com.tribe.onecolive.exception.PropertyValidationException;
import com.tribe.onecolive.exception.RoomValidationException;
import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.CommonRequest;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.tenant.request.UpdateTenantProfileRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantImageResponse;
import com.tribe.onecolive.model.tenant.response.TenantListResponseDTO;
import com.tribe.onecolive.model.tenant.response.TenantRentSummaryDTO;
import com.tribe.onecolive.model.tenant.response.ComprehensiveTenantDashboardResponse;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.AuthenticationService;
import com.tribe.onecolive.service.EmailService;
import com.tribe.onecolive.service.tenant.TenantService;
import com.tribe.onecolive.util.Utils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Tenant Management", description = "Tenant operations and management endpoints")
@RestController
@RequestMapping("/api/tenant")
public class TenantController {

  @Autowired private TenantService tenantService;

  @Autowired private AuthenticationService authenticationService;

  @Autowired private EmailService emailService;

  @Autowired private UserRepository userRepository;

  @Autowired private com.tribe.onecolive.service.rent.RentService rentService;

  @Operation(
      summary = "Add new tenant",
      description = "Create a new tenant and register them in the system with proper property-room assignment validation")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Tenant created successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TenantDetails.class))),
        @ApiResponse(responseCode = "400", description = "Invalid tenant data or room assignment validation failed"),
        @ApiResponse(responseCode = "409", description = "Room is at maximum capacity or tenant already exists")
      })
  @PostMapping
  public ResponseEntity<?> createPost(@RequestBody AddTenantRequest tenantRequest) {
    try {
      // Enhanced validation for property-room assignment
      validateTenantRequest(tenantRequest);
      
      // Validate room availability and capacity
        if (!tenantService.validateRoomAssignment(tenantRequest)) {
          return ResponseEntity.badRequest()
              .body(new APIResponse<String>(false, "Room assignment validation failed. Room may be at capacity or unavailable.", null));
        }
        
        // Check if tenant already exists
        if (tenantService.tenantExistsByEmail(tenantRequest.getEmail())) {
          return ResponseEntity.status(HttpStatus.CONFLICT)
              .body(new APIResponse<String>(false, "Tenant with this email already exists.", null));
        }
      
      TenantDetails saveTenant = tenantService.saveTenantDetails(tenantRequest);
      
      // Create user account for tenant
      RegisterUserDto registerTenant = new RegisterUserDto();
      registerTenant.setEmail(tenantRequest.getEmail());
      registerTenant.setFullName(tenantRequest.getTenantName());
      registerTenant.setMobileNumber(tenantRequest.getMobileNumber());
      registerTenant.setPassword("TribeOne");
      registerTenant.setDateOfOnboarding(Utils.getCurrentDate());
      Set<Role> roles = new HashSet<Role>();
      roles.add(Role.TENANT);
      registerTenant.setRoles(roles);
      authenticationService.signup(registerTenant);

      // Initialize rent records for the new tenant
      try {
        rentService.initializeRentRecordsForNewTenant(saveTenant.getId());
      } catch (Exception e) {
        // Log the error but don't fail the tenant creation
        System.err.println("Failed to initialize rent records for tenant: " + e.getMessage());
      }

      emailService.sendTenantOnboardingNotification(tenantRequest.getEmail());

      return new ResponseEntity<>(saveTenant, HttpStatus.CREATED);
      
    } catch (IllegalArgumentException e) {
       return ResponseEntity.badRequest()
           .body(new APIResponse<String>(false, e.getMessage(), null));
     } catch (Exception e) {
       return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
           .body(new APIResponse<String>(false, "Failed to create tenant: " + e.getMessage(), null));
     }
  }
  
  /**
   * Validate tenant request data
   */
  private void validateTenantRequest(AddTenantRequest request) {
    if (request.getTenantName() == null || request.getTenantName().trim().isEmpty()) {
      throw new TenantValidationException("Tenant name is required");
    }
    if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
      throw new TenantValidationException("Email is required");
    }
    if (request.getMobileNumber() == null || request.getMobileNumber().trim().isEmpty()) {
      throw new TenantValidationException("Mobile number is required");
    }
    if (request.getPropertyId() == null) {
      throw new PropertyValidationException("Property ID is required");
    }
    if (request.getRoomId() == null || request.getRoomId().trim().isEmpty()) {
      throw new RoomValidationException("Room ID is required");
    }
    if (request.getRoomOccupancy() == null || request.getRoomOccupancy().trim().isEmpty()) {
      throw new TenantValidationException("Room occupancy type is required");
    }
  }

  @Operation(
      summary = "Get available rooms",
      description = "Retrieve list of available rooms for tenants")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Available rooms retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data")
      })
  @GetMapping("/getAvailableRooms")
  public ResponseEntity<APIResponse<Object>> getAvailableRooms(@RequestBody CommonRequest request) {
    List<String> rooms = tenantService.getAvailableRooms(request);
    APIResponse<Object> response =
        new APIResponse<>(true, "Available rooms fetched successfully", rooms);
    return new ResponseEntity<>(response, HttpStatus.OK);
  }

  @Operation(summary = "Get property list", description = "Retrieve list of all properties")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Property list retrieved successfully")
      })
  @GetMapping("/getPropertyList")
  public ResponseEntity<APIResponse<Object>> getPropertyList() {
    APIResponse<Object> response = tenantService.getPropertyList();
    return new ResponseEntity<>(response, HttpStatus.OK);
  }

  @GetMapping("/testMail")
  public String getMethodName() {
    emailService.sendTenantOnboardingNotification("akashydv0002@gmail.com");
    return new String();
  }

  @GetMapping
  public ResponseEntity<APIResponse<List<TenantListResponseDTO>>> getAllTenants() {
    // Get the currently authenticated user
    User currentUser = Utils.getCurrentAuthenticatedUser(userRepository);

    List<TenantListResponseDTO> tenants;

    // Check if the user is a property owner
    if (currentUser.getRoles().contains(Role.PROPERTY_OWNER)) {
      // Property owners can only see their own tenants
      List<TenantDetails> tenantEntities = tenantService.getTenantDetailsByCurrentUser();
      tenants = new ArrayList<>();
      for (TenantDetails td : tenantEntities) {
        tenants.add(tenantService.toListDto(td));
      }
    } else {
      // Other roles (like APP_ADMIN) can see all tenants
      tenants = tenantService.getAllTenantListDtos();
    }

    return new ResponseEntity<>(
        new APIResponse<>(true, "Tenants retrieved successfully", tenants), HttpStatus.OK);
  }

  @GetMapping("/self")
  public ResponseEntity<APIResponse<TenantListResponseDTO>> getTenantDetails() {
    // Derive identity from the authenticated JWT (sub = email), not from a request body.
    User currentUser = Utils.getCurrentAuthenticatedUser(userRepository);
    TenantListResponseDTO tenantDto =
        tenantService.getTenantDetailDtoByEmail(currentUser.getEmail());
    return new ResponseEntity<>(
        new APIResponse<>(true, "Tenant details retrieved successfully", tenantDto), HttpStatus.OK);
  }

  @Operation(
      summary = "Update tenant profile",
      description = "Update the authenticated tenant's profile details such as name, image, email, mobile number and address.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Tenant profile updated successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TenantDetails.class))),
        @ApiResponse(responseCode = "400", description = "Invalid tenant profile data"),
        @ApiResponse(responseCode = "404", description = "Tenant not found")
      })
  @PutMapping("/update")
  public ResponseEntity<?> updateTenantProfile(
      @RequestBody UpdateTenantProfileRequest request) {
    try {
      User currentUser = Utils.getCurrentAuthenticatedUser(userRepository);
      TenantDetails existing =
          tenantService.getTenantDetailsById(request.getTenantId()).orElseThrow();
      boolean isSelf =
          currentUser.getEmail() != null
              && existing.getEmail() != null
              && currentUser.getEmail().equalsIgnoreCase(existing.getEmail());
      boolean isOwner =
          existing.getUserId() != null && existing.getUserId().equals(currentUser.getId());
      boolean isAdmin =
          currentUser.getRoles() != null && currentUser.getRoles().contains(Role.APP_ADMIN);
      if (!isSelf && !isOwner && !isAdmin) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(new APIResponse<>(false, "You are not authorized to update this profile", null));
      }

      if (request.getTenantName() != null) {
        existing.setTenantName(request.getTenantName());
      }
      if (request.getTenantImage() != null) {
        existing.setTenantImage(request.getTenantImage());
      }
      if (request.getEmail() != null) {
        existing.setEmail(request.getEmail());
      }
      if (request.getMobileNumber() != null) {
        existing.setMobileNumber(request.getMobileNumber());
      }
      if (request.getAddress() != null) {
        existing.setAddress(request.getAddress());
      }
      TenantDetails updated = tenantService.updateTenantDetails(request.getTenantId(), existing);
      return new ResponseEntity<>(
          new APIResponse<>(true, "Tenant profile updated successfully", updated), HttpStatus.OK);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error updating tenant profile: " + e.getMessage(), null));
    }
  }

  @PutMapping("/updateTenantRentDetails")
  public ResponseEntity<APIResponse<String>> updateTenantRentDetails(
      @RequestBody UpdateTenantRent updateTenantRent) {
    try {
      tenantService.updateTenantRentDetails(
          updateTenantRent.getTenantId(),
          updateTenantRent.getRoomRentAmount(),
          updateTenantRent.getTotalPendingAmount(),
          updateTenantRent.getIsRentPaid());
      return ResponseEntity.ok(new APIResponse<>(true, "Tenant rent details updated successfully", null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error updating tenant rent details: " + e.getMessage(), null));
    }
  }

  /**
   * Assign tenant to a specific room
   */
  @PostMapping("/assign-room")
  public ResponseEntity<APIResponse<String>> assignTenantToRoom(
      @RequestParam Long tenantId,
      @RequestParam Long roomId) {
    try {
      boolean success = tenantService.assignTenantToRoom(tenantId, roomId);
      if (success) {
        return ResponseEntity.ok(new APIResponse<>(true, "Tenant successfully assigned to room", null));
      } else {
        return ResponseEntity.badRequest()
            .body(new APIResponse<>(false, "Failed to assign tenant to room", null));
      }
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(new APIResponse<>(false, e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error assigning tenant to room: " + e.getMessage(), null));
    }
  }

  /**
   * Reassign tenant from one room to another
   */
  @PutMapping("/reassign-room")
  public ResponseEntity<APIResponse<String>> reassignTenantToRoom(
      @RequestParam Long tenantId,
      @RequestParam Long newRoomId) {
    try {
      boolean success = tenantService.reassignTenantToRoom(tenantId, newRoomId, "System reassignment");
      if (success) {
        return ResponseEntity.ok(new APIResponse<>(true, "Tenant successfully reassigned to new room", null));
      } else {
        return ResponseEntity.badRequest()
            .body(new APIResponse<>(false, "Failed to reassign tenant to new room", null));
      }
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(new APIResponse<>(false, e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error reassigning tenant to room: " + e.getMessage(), null));
    }
  }

  /**
   * Vacate tenant from current room
   */
  @DeleteMapping("/vacate-room")
  public ResponseEntity<APIResponse<String>> vacateTenantFromRoom(
      @RequestParam Long tenantId) {
    try {
      boolean success = tenantService.vacateTenantFromRoom(tenantId);
      if (success) {
        return ResponseEntity.ok(new APIResponse<>(true, "Tenant successfully vacated from room", null));
      } else {
        return ResponseEntity.badRequest()
            .body(new APIResponse<>(false, "Failed to vacate tenant from room", null));
      }
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(new APIResponse<>(false, e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error vacating tenant from room: " + e.getMessage(), null));
    }
  }

  /**
   * Get tenant's current room assignment details
   */
  @GetMapping("/room-assignment/{tenantId}")
  public ResponseEntity<APIResponse<Object>> getTenantRoomAssignment(
      @PathVariable Long tenantId) {
    try {
      var roomAssignment = tenantService.getTenantRoomAssignment(tenantId);
      return ResponseEntity.ok(new APIResponse<>(true, "Tenant room assignment retrieved successfully", roomAssignment));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(new APIResponse<>(false, e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving tenant room assignment: " + e.getMessage(), null));
    }
  }

  /**
   * Get all available rooms for tenant assignment
   */
  @GetMapping("/available-rooms-for-assignment")
  public ResponseEntity<APIResponse<Object>> getAvailableRoomsForAssignment(
      @RequestParam Long propertyId) {
    try {
      var availableRooms = tenantService.getAvailableRoomsForAssignment(propertyId);
      return ResponseEntity.ok(new APIResponse<>(true, "Available rooms retrieved successfully", availableRooms));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving available rooms: " + e.getMessage(), null));
    }
  }

  @GetMapping("/comprehensive-dashboard")
  public APIResponse<ComprehensiveTenantDashboardResponse> getComprehensiveTenantDashboard() {
    try {
      ComprehensiveTenantDashboardResponse dashboard = tenantService.getComprehensiveTenantDashboard();
      return new APIResponse<>(true, "Comprehensive tenant dashboard retrieved successfully", dashboard);
    } catch (Exception e) {
      return new APIResponse<>(false, "Failed to retrieve comprehensive tenant dashboard: " + e.getMessage(), null);
    }
  }

  @Operation(
      summary = "Upload tenant image",
      description = "Upload an image for a tenant. The image is stored as BLOB and served via a dedicated endpoint.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Image uploaded successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = TenantImageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid file or tenant not found")
      })
  @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<APIResponse<TenantImageResponse>> uploadTenantImage(
      @RequestParam("file") MultipartFile file, @RequestParam Long tenantId) {
    try {
      TenantImageResponse response = tenantService.uploadTenantImage(file, tenantId);
      return ResponseEntity.ok(new APIResponse<>(true, "Image uploaded successfully", response));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(new APIResponse<>(false, e.getMessage(), null));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error uploading image: " + e.getMessage(), null));
    }
  }

  @Operation(
      summary = "Get tenant images",
      description = "Retrieve all images associated with a tenant.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Tenant images retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = TenantImageResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid tenant ID")
      })
  @GetMapping("/images/{tenantId}")
  public ResponseEntity<APIResponse<List<TenantImageResponse>>> getTenantImages(
      @PathVariable Long tenantId) {
    try {
      List<TenantImageResponse> images = tenantService.getTenantImages(tenantId);
      return ResponseEntity.ok(
          new APIResponse<>(true, "Tenant images retrieved successfully", images));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(new APIResponse<>(false, "Error retrieving images: " + e.getMessage(), null));
    }
  }
}
