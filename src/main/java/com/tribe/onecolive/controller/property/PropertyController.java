package com.tribe.onecolive.controller.property;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Property Management", description = "Property management and operations endpoints")
@RestController
@RequestMapping("/api/property")
@io.swagger.v3.oas.annotations.Hidden
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    @Operation(summary = "Add property", description = "Add a new property to the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Property added successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid property data"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @PostMapping("/addProperty")
    public ResponseEntity<APIResponse<Object>> postMethodName(@RequestBody PropertyDetailsRequest request) {
        if (request == null) {
            return ResponseEntity.ok(new APIResponse<>(false, "Bad Request", null));
        }

        APIResponse<Object> result = propertyService.addProperty(request);
        
        if (result == null) {
            return ResponseEntity.internalServerError().body(new APIResponse<>(false, "Internal Server Error", null));
        }
        
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Update property", description = "Update existing property details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Property updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid property data"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @PostMapping("/updateProperty")
    public ResponseEntity<APIResponse<Object>> updateProperty(@RequestBody PropertyDetailsRequest request) {
        if (request == null) {
            return ResponseEntity.ok(new APIResponse<>(false, "Bad Request", null));
        }
        APIResponse<Object> result = propertyService.updateProperty(request);
        if (result == null) {
            return ResponseEntity.internalServerError().body(new APIResponse<>(false, "Internal Server Error", null));
        }
        return ResponseEntity.ok(result);
    }

    //get properties by user id
    @Operation(summary = "Get properties by user", description = "Retrieve all properties owned by the current user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Properties retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied - PROPERTY_OWNER role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @GetMapping("/getPropertiesByUserId")
    public ResponseEntity<APIResponse<Object>> getPropertiesByUserId() {
        APIResponse<Object> result = propertyService.getPropertiesByUserId();
        if (result == null) {
            return ResponseEntity.internalServerError().body(new APIResponse<>(false, "Internal Server Error", null));
        }
        return ResponseEntity.ok(result);
    }
    
    
}
