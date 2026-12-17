package com.keshavnest.keshavnest.controller;

import com.keshavnest.keshavnest.model.property.PropertyDetailsDTO;
import com.keshavnest.keshavnest.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Component("propertyControllerV1")
@RestController
@RequestMapping("/api/v1/properties")
public class PropertyController {

    private final PropertyService propertyService;

    @Autowired
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    /**
     * Handles the comprehensive update of a property listing, including general details and associated rooms.
     * @param propertyId The ID of the property to be updated.
     * @param updatedDetailsDTO DTO containing all necessary updated information.
     * @return A ResponseEntity containing the updated PropertyDetailsDTO or appropriate status code.
     */
    @PutMapping("/{propertyId}/update-listing")
    public ResponseEntity<PropertyDetailsDTO> updatePropertyListing(
            @PathVariable Long propertyId, 
            @RequestBody PropertyDetailsDTO updatedDetailsDTO) {

        if (propertyId == null || updatedDetailsDTO == null) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }

        try {
            // Delegate the complex update logic to the service layer
            propertyService.updatePropertyListing(propertyId, updatedDetailsDTO);

            // Assuming success means we return the received DTO (or ideally, a newly retrieved/saved one)
            return new ResponseEntity<>(updatedDetailsDTO, HttpStatus.OK);
        } catch (Exception e) {
            // Log the exception in a real application
            System.err.println("Error updating property listing for ID " + propertyId + ": " + e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Endpoint to update only general details of the property (without touching room structure).
     */
    @PutMapping("/{propertyId}/details-only")
    public ResponseEntity<PropertyDetailsDTO> updatePropertyDetailsOnly(
            @PathVariable Long propertyId, 
            @RequestBody PropertyDetailsDTO updatedDetailsDTO) {

        if (propertyId == null || updatedDetailsDTO == null) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
        
        try {
            // Delegate the simple update logic to the service layer
            PropertyDetailsDTO result = propertyService.updatePropertyDetails(propertyId, updatedDetailsDTO);
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            System.err.println("Error updating property details for ID " + propertyId + ": " + e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}