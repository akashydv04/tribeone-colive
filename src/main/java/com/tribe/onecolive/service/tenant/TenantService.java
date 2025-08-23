package com.tribe.onecolive.service.tenant;

import com.tribe.onecolive.controller.property.PropertyService;
import com.tribe.onecolive.exception.PostNotFoundException;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

import jakarta.transaction.Transactional;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.CommonRequest;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.response.TenantDetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TenantService {

    @Autowired
    private TenantRepository tenantDetailsRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    PropertyService propertyService;

    Long tenantId;

    public TenantDetails saveTenantDetails(AddTenantRequest addTenantRequest) {
        // Get the currently authenticated user
        User user = Utils.getCurrentAuthenticatedUser(userRepository);

        // You can validate the tenant details before saving
        validateTenantDetails(addTenantRequest);

        // You can associate the tenant details with the user if needed
        addTenantRequest.setUserId(user.getId());
        TenantDetails details = new TenantDetails();
        details.setTenantName(addTenantRequest.getTenantName());
        details.setTenantImage(addTenantRequest.getTenantImage());
        details.setEmail(addTenantRequest.getEmail());
        details.setDateOfBirth(addTenantRequest.getDateOfBirth());
        details.setAddress(addTenantRequest.getAddress());
        details.setJobAddress(addTenantRequest.getJobAddress());
        details.setOccupation(addTenantRequest.getOccupation());
        details.setGender(addTenantRequest.getGender());
        details.setAddressProofType(addTenantRequest.getAddressProofType());
        details.setMobileNumber(addTenantRequest.getMobileNumber());
        details.setUserId(user.getId());
        details.setRoomId(addTenantRequest.getRoomId());
        details.setRoomOccupancy(addTenantRequest.getRoomOccupancy());
        
        // Fetch room rent from PropertyService and adjust based on occupancy
        Double roomRent = calculateAdjustedRoomRent(addTenantRequest);
        details.setRoomRentAmount(roomRent);
        details.setTotalPendingAmount(roomRent);
        details.setIsRentPaid(false);

        if(isTenantExists(addTenantRequest)){
            details.setId(tenantId);
        }

        // Mark the room as booked in PropertyService
        if (addTenantRequest.getPropertyId() != null && addTenantRequest.getRoomId() != null) {
            propertyService.markRoomAsBooked(addTenantRequest.getPropertyId().toString(), addTenantRequest.getRoomId());
        }

        return tenantDetailsRepository.save(details);
    }

    /**
     * Calculate adjusted room rent based on property rent and occupancy
     * @param addTenantRequest The tenant request containing property ID and occupancy
     * @return Adjusted room rent amount
     */
    private Double calculateAdjustedRoomRent(AddTenantRequest addTenantRequest) {
        // If rent amount is already provided in the request, use it
        if (addTenantRequest.getRentAmount() != null && addTenantRequest.getRentAmount() > 0) {
            return addTenantRequest.getRentAmount();
        }
        
        // Fetch base room rent from PropertyService
        Double baseRoomRent = 0.0;
        if (addTenantRequest.getPropertyId() != null) {
            baseRoomRent = propertyService.getRoomRentByPropertyId(addTenantRequest.getPropertyId().toString());
        }
        
        // Adjust rent based on occupancy
        String occupancy = addTenantRequest.getRoomOccupancy();
        if (occupancy != null && baseRoomRent > 0) {
            switch (occupancy.toLowerCase()) {
                case "single":
                case "1":
                    return baseRoomRent; // Full rent for single occupancy
                case "double":
                case "2":
                    return baseRoomRent / 2.0; // Half rent for double occupancy
                case "triple":
                case "3":
                    return baseRoomRent / 3.0; // One-third rent for triple occupancy
                case "quad":
                case "4":
                    return baseRoomRent / 4.0; // One-fourth rent for quad occupancy
                default:
                    // Try to parse as number
                    try {
                        int occupancyCount = Integer.parseInt(occupancy);
                        if (occupancyCount > 0) {
                            return baseRoomRent / occupancyCount;
                        }
                    } catch (NumberFormatException e) {
                        // If parsing fails, return base rent
                    }
                    return baseRoomRent;
            }
        }
        
        return baseRoomRent;
    }

    private boolean isTenantExists(AddTenantRequest request) {
        List<TenantDetails> tenants = getAllTenantDetails();
        for (TenantDetails tenant : tenants) {
            if (tenant.getEmail().equalsIgnoreCase(request.getEmail()) || tenant.getMobileNumber().equalsIgnoreCase(request.getMobileNumber())) {
                tenantId = tenant.getId();
                return true;
            }
        }
        return false;
    }

    public List<TenantDetails> getAllTenantDetails() {
        return tenantDetailsRepository.findAll();
    }

    public Optional<TenantDetails> getTenantDetailsById(Long id) {
        return Optional.ofNullable(tenantDetailsRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException("Tenant not found with ID: " + id)));
    }

    public void deleteTenantDetails(Long id) {
        if (!tenantDetailsRepository.existsById(id)) {
            throw new PostNotFoundException("Tenant not found with ID: " + id);
        }
        tenantDetailsRepository.deleteById(id);
    }

    public TenantDetails updateTenantDetails(Long id, TenantDetails tenantDetails) {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);

        if (!tenantDetailsRepository.existsById(id)) {
            throw new PostNotFoundException("Tenant not found with ID: " + id);
        }

        tenantDetails.setUserId(user.getId());
        tenantDetails.setId(id);
        return tenantDetailsRepository.save(tenantDetails);
    }

    public List<TenantDetails> getTenantDetailsByCurrentUser() {
        // Get the currently authenticated user
        User user = Utils.getCurrentAuthenticatedUser(userRepository);

        // Return tenant details associated with the current user
        return tenantDetailsRepository.findByUserId(user.getId());
    }

    private void validateTenantDetails(AddTenantRequest tenantDetails) {
        if (tenantDetails.getTenantName() == null || tenantDetails.getTenantName().isEmpty()) {
            throw new IllegalArgumentException("Tenant name is required");
        }
        if (tenantDetails.getEmail() != null && tenantDetails.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty if provided");
        }
        if (tenantDetails.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        if (tenantDetails.getAddress() == null || tenantDetails.getAddress().isEmpty()) {
            throw new IllegalArgumentException("Address is required");
        }
        if (tenantDetails.getJobAddress() == null || tenantDetails.getJobAddress().isEmpty()) {
            throw new IllegalArgumentException("Job address is required");
        }
        if (tenantDetails.getOccupation() == null || tenantDetails.getOccupation().isEmpty()) {
            throw new IllegalArgumentException("Occupation is required");
        }
        if (tenantDetails.getGender() == null || tenantDetails.getGender().isEmpty()) {
            throw new IllegalArgumentException("Gender is required");
        }
        if (tenantDetails.getAddressProofType() == null || tenantDetails.getAddressProofType().isEmpty()) {
            throw new IllegalArgumentException("Address proof type is required");
        }
        if (tenantDetails.getMobileNumber() == null || tenantDetails.getMobileNumber().isEmpty()) {
            throw new IllegalArgumentException("Mobile number is required");
        }
        
        // Check for duplicate email or mobile number
        if (tenantDetails.getEmail() != null && tenantDetailsRepository.findByEmail(tenantDetails.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Tenant with email " + tenantDetails.getEmail() + " already exists");
        }
        if (tenantDetails.getMobileNumber() != null && tenantDetailsRepository.findByMobileNumber(tenantDetails.getMobileNumber()).isPresent()) {
            throw new IllegalArgumentException("Tenant with mobile number " + tenantDetails.getMobileNumber() + " already exists");
        }
    }

    public TenantDetails getTenantByEmail(String email) {
        return tenantDetailsRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Tenant with email " + email + " not found"));
    }

    @Transactional
    public void updateTenantRentDetails(Long tenantId, double roomRentAmount, double totalPendingAmount, Boolean isRentPaid) {
        tenantDetailsRepository.updateRentDetails(tenantId, roomRentAmount, totalPendingAmount, isRentPaid);
    }

    public List<String> getAvailableRooms(CommonRequest request) {
        // Your implementation to get available rooms
        int totalRoomsCount = propertyService.getTotalRoomsCount(request.getPropertyId().toString());
        List<String> availableRooms = new ArrayList<>();
        for (int i = 1; i <= totalRoomsCount; i++) {
            availableRooms.add("TribeOne " + i);
        }

        // Return the list of available rooms
        List<TenantDetails> availableRoomsList = new ArrayList<TenantDetails>();
        availableRoomsList = getTenantDetailsByCurrentUser();
        for (TenantDetails tenant : availableRoomsList) {
            availableRooms.remove(tenant.getRoomId());
        }

        return availableRooms;
    }

    public APIResponse<Object> getPropertyList() {
        // Your implementation to get property list
        APIResponse<Object> response = propertyService.getPropertiesByUserId();
        
        return response;
    }

}
