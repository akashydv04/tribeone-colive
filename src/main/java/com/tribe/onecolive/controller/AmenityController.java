package com.tribe.onecolive.controller;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.property.PropertyAmenityCatalog;
import com.tribe.onecolive.model.property.PropertyAmenityOption;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/v1")
public class AmenityController {
    
    private static final Logger logger = LoggerFactory.getLogger(AmenityController.class);

    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    @GetMapping("/amenities")
    public ResponseEntity<APIResponse<List<PropertyAmenityOption>>> getPropertyAmenities() {
        try {
            return ResponseEntity.ok(
                new APIResponse<>(
                    true, "Property amenities retrieved successfully", PropertyAmenityCatalog.getOptions()));
        } catch (Exception e) {
            logger.error("Error retrieving amenities", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}