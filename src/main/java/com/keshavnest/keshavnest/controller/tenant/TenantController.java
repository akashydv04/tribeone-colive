package com.keshavnest.keshavnest.controller.tenant;

import com.keshavnest.keshavnest.exception.TenantValidationException;
import com.keshavnest.keshavnest.exception.PropertyValidationException;
import com.keshavnest.keshavnest.exception.RoomValidationException;
import com.keshavnest.keshavnest.model.APIResponse;
import com.keshavnest.keshavnest.model.CommonRequest;
import com.keshavnest.keshavnest.model.RegisterUserDto;
import com.keshavnest.keshavnest.model.Role;
import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.model.tenant.request.AddTenantRequest;
import com.keshavnest.keshavnest.model.tenant.request.TenantDetailRequest;
import com.keshavnest.keshavnest.model.tenant.response.TenantDetails;
import com.keshavnest.keshavnest.model.tenant.response.ComprehensiveTenantDashboardResponse;
import com.keshavnest.keshavnest.repository.UserRepository;
import com.keshavnest.keshavnest.service.AuthenticationService;
import com.keshavnest.keshavnest.service.EmailService;
import com.keshavnest.keshavnest.service.tenant.TenantService;
import com.keshavnest.keshavnest.util.Utils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
  public ResponseEntity<List<TenantDetails>> getAllTenants() {
    // Get the currently authenticated user
    User currentUser = Utils.getCurrentAuthenticatedUser(userRepository);

    List<TenantDetails> tenants;

    // Check if the user is a property owner
    if (currentUser.getRoles().contains(Role.PROPERTY_OWNER)) {
      // Property owners can only see their own tenants
      tenants = tenantService.getTenantDetailsByCurrentUser();
    } else {
      // Other roles (like APP_ADMIN) can see all tenants
      tenants = tenantService.getAllTenantDetails();
    }

    return new ResponseEntity<>(tenants, HttpStatus.OK);
  }

  @GetMapping("/self")
  public ResponseEntity<TenantDetails> getTenantDetails(@RequestBody TenantDetailRequest request) {
    TenantDetails tenants = tenantService.getTenantByEmail(request.getTenantId());
    return new ResponseEntity<>(tenants, HttpStatus.OK);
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
}
