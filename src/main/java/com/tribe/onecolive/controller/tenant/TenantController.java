package com.tribe.onecolive.controller.tenant;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.CommonRequest;
import com.tribe.onecolive.model.CommonSuccessResponse;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.tenant.request.TenantDetailRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.AuthenticationService;
import com.tribe.onecolive.service.EmailService;
import com.tribe.onecolive.service.tenant.TenantService;
import com.tribe.onecolive.util.Utils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@Tag(name = "Tenant Management", description = "Tenant operations and management endpoints")
@RestController
@RequestMapping("/api/tenant")
public class TenantController {

    @Autowired
    private TenantService tenantService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.tribe.onecolive.service.rent.RentService rentService;

    @Operation(summary = "Add new tenant", description = "Create a new tenant and register them in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Tenant created successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = TenantDetails.class))),
        @ApiResponse(responseCode = "400", description = "Invalid tenant data")
    })
    @PostMapping
    public ResponseEntity<TenantDetails> createPost(@RequestBody AddTenantRequest tenantRequest) {
        TenantDetails saveTenant = tenantService.saveTenantDetails(tenantRequest);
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
    }


    @Operation(summary = "Get available rooms", description = "Retrieve list of available rooms for tenants")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Available rooms retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    @GetMapping("/getAvailableRooms")
    public ResponseEntity<APIResponse<Object>> getAvailableRooms(@RequestBody CommonRequest request) {
        List<String> rooms = tenantService.getAvailableRooms(request);
        APIResponse<Object> response = new APIResponse<>(true, "Available rooms fetched successfully", rooms);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Operation(summary = "Get property list", description = "Retrieve list of all properties")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Property list retrieved successfully")
    })
    @GetMapping("/getPropertyList")
    public ResponseEntity<APIResponse<Object>> getPropertyList() {
        APIResponse<Object> response = tenantService.getPropertyList();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/testMail")
    public String getMethodName() {
        emailService.sendTenantOnboardingNotification("akashydv04@gmail.com");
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
    public ResponseEntity<CommonSuccessResponse> updateTenantRentDetails(
            @RequestBody UpdateTenantRent request) {
        try {
            tenantService.updateTenantRentDetails(request.getTenantId(), request.getRoomRentAmount(), request.getTotalPendingAmount(), request.getIsRentPaid());
            CommonSuccessResponse response = new CommonSuccessResponse("Tenant rent details updated successfully", HttpStatus.OK.value(),"success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Error while updating tenant rent details");
        }
    }

}
