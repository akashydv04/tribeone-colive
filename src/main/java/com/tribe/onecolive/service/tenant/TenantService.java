package com.tribe.onecolive.service.tenant;

import com.tribe.onecolive.controller.property.PropertyService;
import com.tribe.onecolive.exception.PostNotFoundException;
import com.tribe.onecolive.exception.TenantValidationException;
import com.tribe.onecolive.exception.RoomValidationException;
import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.CommonRequest;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.v2.TenantResponseDTO;
import com.tribe.onecolive.model.tenant.response.ComprehensiveTenantDashboardResponse;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.model.tenant.response.TenantListResponseDTO;
import com.tribe.onecolive.model.tenant.response.TenantRentSummaryDTO;
import com.tribe.onecolive.model.tenant.response.TenantImage;
import com.tribe.onecolive.model.tenant.response.TenantImageResponse;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantImageRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class TenantService {

  @Autowired private TenantRepository tenantDetailsRepository;

  @Autowired private UserRepository userRepository;

  @Autowired private RentRepository rentRepository;

  @Autowired private TenantImageRepository tenantImageRepository;

  @Autowired PropertyService propertyService;

  @Autowired private com.tribe.onecolive.service.room.RoomService roomService;

  // Removed problematic repository dependencies

  Long tenantId;

  @Transactional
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

    if (isTenantExists(addTenantRequest)) {
      details.setId(tenantId);
    }

    Long roomIdForAssignment = null;
    if (addTenantRequest.getPropertyId() != null && addTenantRequest.getRoomId() != null) {
      try {
        roomIdForAssignment = Long.parseLong(addTenantRequest.getRoomId());
      } catch (NumberFormatException e) {
        if (addTenantRequest.getRoomNumber() == null) {
          throw new RoomValidationException("Invalid room ID format: " + addTenantRequest.getRoomId());
        }
        var room = roomService.findRoomByPropertyAndRoomNumber(
                addTenantRequest.getPropertyId(), addTenantRequest.getRoomNumber())
            .orElseThrow(
                () -> new RoomValidationException(
                    "Room not found with number: " + addTenantRequest.getRoomNumber()));
        roomIdForAssignment = room.getId();
        addTenantRequest.setRoomId(roomIdForAssignment.toString());
        details.setRoomId(roomIdForAssignment.toString());
      }

      propertyService.markRoomAsBooked(
          addTenantRequest.getPropertyId().toString(), roomIdForAssignment.toString());
    }

    TenantDetails savedTenant = tenantDetailsRepository.save(details);
    if (roomIdForAssignment != null) {
      roomService.assignTenantToRoom(roomIdForAssignment, savedTenant.getId());
    }

    return savedTenant;
  }

  /**
   * Calculate adjusted room rent based on property rent and occupancy
   *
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
      baseRoomRent =
          propertyService.getRoomRentByPropertyId(addTenantRequest.getPropertyId().toString());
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
      if (tenant.getEmail().equalsIgnoreCase(request.getEmail())
          || tenant.getMobileNumber().equalsIgnoreCase(request.getMobileNumber())) {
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
    return Optional.ofNullable(
        tenantDetailsRepository
            .findById(id)
            .orElseThrow(() -> new PostNotFoundException("Tenant not found with ID: " + id)));
  }

  public void deleteTenantDetails(Long id) {
    if (!tenantDetailsRepository.existsById(id)) {
      throw new PostNotFoundException("Tenant not found with ID: " + id);
    }
    tenantDetailsRepository.deleteById(id);
  }

  public TenantDetails updateTenantDetails(Long id, TenantDetails tenantDetails) {
    TenantDetails existing =
        tenantDetailsRepository
            .findById(id)
            .orElseThrow(() -> new PostNotFoundException("Tenant not found with ID: " + id));

    // Preserve the property owner's userId so tenant self-edits don't overwrite ownership.
    if (tenantDetails.getUserId() == null) {
      tenantDetails.setUserId(existing.getUserId());
    }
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
      throw new TenantValidationException("Tenant name is required");
    }
    if (tenantDetails.getEmail() != null && tenantDetails.getEmail().isEmpty()) {
      throw new TenantValidationException("Email cannot be empty if provided");
    }
    if (tenantDetails.getDateOfBirth() == null) {
      throw new TenantValidationException("Date of birth is required");
    }
    if (tenantDetails.getAddress() == null || tenantDetails.getAddress().isEmpty()) {
      throw new TenantValidationException("Address is required");
    }
    if (tenantDetails.getJobAddress() == null || tenantDetails.getJobAddress().isEmpty()) {
      throw new TenantValidationException("Job address is required");
    }
    if (tenantDetails.getOccupation() == null || tenantDetails.getOccupation().isEmpty()) {
      throw new TenantValidationException("Occupation is required");
    }
    if (tenantDetails.getGender() == null || tenantDetails.getGender().isEmpty()) {
      throw new TenantValidationException("Gender is required");
    }
    if (tenantDetails.getAddressProofType() == null
        || tenantDetails.getAddressProofType().isEmpty()) {
      throw new TenantValidationException("Address proof type is required");
    }
    if (tenantDetails.getMobileNumber() == null || tenantDetails.getMobileNumber().isEmpty()) {
      throw new TenantValidationException("Mobile number is required");
    }

    // Check for duplicate email or mobile number
    if (tenantDetails.getEmail() != null
        && tenantDetailsRepository.findByEmail(tenantDetails.getEmail()).isPresent()) {
      throw new TenantValidationException(
          "Tenant with email " + tenantDetails.getEmail() + " already exists");
    }
    if (tenantDetails.getMobileNumber() != null
        && tenantDetailsRepository
            .findByMobileNumber(tenantDetails.getMobileNumber())
            .isPresent()) {
      throw new TenantValidationException(
          "Tenant with mobile number " + tenantDetails.getMobileNumber() + " already exists");
    }
  }

  public TenantDetails getTenantByEmail(String email) {
    return tenantDetailsRepository
        .findByEmail(email)
        .orElseThrow(
            () -> new TenantValidationException("Tenant with email " + email + " not found"));
  }

  @Transactional
  public void updateTenantRentDetails(
      Long tenantId, double roomRentAmount, double totalPendingAmount, Boolean isRentPaid) {
    tenantDetailsRepository.updateRentDetails(
        tenantId, roomRentAmount, totalPendingAmount, isRentPaid);
  }

  /**
   * Build a structured rent summary DTO for a tenant, computing rent status and days overdue
   * from the tenant's latest Rent record.
   */
  public TenantRentSummaryDTO buildRentSummary(TenantDetails tenant) {
    TenantRentSummaryDTO summary = new TenantRentSummaryDTO();
    summary.setRoomRentAmount(tenant.getRoomRentAmount());
    summary.setTotalPendingAmount(tenant.getTotalPendingAmount());
    summary.setIsRentPaid(tenant.getIsRentPaid());

    Boolean isRentPaid = tenant.getIsRentPaid();
    Double pending = tenant.getTotalPendingAmount() != null ? tenant.getTotalPendingAmount() : 0.0;

    String rentStatus;
    Integer daysOverdue = 0;
    String dueDate = null;

    // Look up the latest rent record for this tenant to get due date
    if (tenant.getId() != null) {
      List<Rent> rents = rentRepository.findByTenantId(tenant.getId());
      if (!rents.isEmpty()) {
        Rent latestRent = rents.get(0); // findByTenantId returns unsorted; use first as latest
        dueDate = latestRent.getDueDate();
        Boolean rentPaid = latestRent.getIsPaid();
        if (rentPaid != null && rentPaid) {
          rentStatus = "PAID";
        } else if (dueDate != null && !dueDate.isEmpty()) {
          try {
            LocalDate due = LocalDate.parse(dueDate, DateTimeFormatter.ISO_DATE);
            LocalDate now = LocalDate.now();
            if (now.isAfter(due)) {
              daysOverdue = (int) java.time.temporal.ChronoUnit.DAYS.between(due, now);
              rentStatus = "OVERDUE";
            } else {
              rentStatus = "PENDING";
            }
          } catch (Exception e) {
            rentStatus = pending > 0 ? "PENDING" : "PAID";
          }
        } else {
          rentStatus = pending > 0 ? "PENDING" : "PAID";
        }
      } else {
        rentStatus = pending > 0 ? "PENDING" : "PAID";
      }
    } else {
      rentStatus = pending > 0 ? "PENDING" : "PAID";
    }

    if (isRentPaid != null && isRentPaid) {
      rentStatus = "PAID";
      daysOverdue = 0;
    }

    summary.setRentStatus(rentStatus);
    summary.setDaysOverdue(daysOverdue);
    summary.setDueDate(dueDate);
    return summary;
  }

  /**
   * Convert a TenantDetails entity to a TenantListResponseDTO including structured rent summary.
   */
  public TenantListResponseDTO toListDto(TenantDetails tenant) {
    TenantListResponseDTO dto = new TenantListResponseDTO();
    dto.setId(tenant.getId());
    dto.setUserId(tenant.getUserId());
    dto.setTenantName(tenant.getTenantName());
    dto.setEmail(tenant.getEmail());
    dto.setMobileNumber(tenant.getMobileNumber());
    dto.setRoomId(tenant.getRoomId());
    dto.setRoomOccupancy(tenant.getRoomOccupancy());
    dto.setAddress(tenant.getAddress());
    dto.setTenantImage(tenant.getTenantImage());
    dto.setDateOfBirth(tenant.getDateOfBirth());
    dto.setJobAddress(tenant.getJobAddress());
    dto.setOccupation(tenant.getOccupation());
    dto.setGender(tenant.getGender());
    dto.setAddressProofType(tenant.getAddressProofType());
    if (tenant.getUserId() != null) {
      userRepository
          .findById(tenant.getUserId())
          .ifPresent(
              owner -> {
                dto.setOwnerEmail(owner.getEmail());
                dto.setOwnerMobileNumber(owner.getMobileNumber());
              });
    }
    dto.setRentSummary(buildRentSummary(tenant));
    return dto;
  }

  /**
   * Return all tenants as structured DTOs with rent summary.
   */
  public List<TenantListResponseDTO> getAllTenantListDtos() {
    List<TenantDetails> tenants = tenantDetailsRepository.findAll();
    List<TenantListResponseDTO> dtos = new ArrayList<>();
    for (TenantDetails tenant : tenants) {
      dtos.add(toListDto(tenant));
    }
    return dtos;
  }

  /**
   * Return a tenant's details as a structured DTO by email.
   */
  public TenantListResponseDTO getTenantDetailDtoByEmail(String email) {
    TenantDetails tenant = getTenantByEmail(email);
    return toListDto(tenant);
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

  /**
   * Validate room assignment for tenant
   */
  public boolean validateRoomAssignment(AddTenantRequest request) {
    try {
      // Check if property exists
      if (request.getPropertyId() == null) {
        return false;
      }

      // Check if room exists and has capacity
      if (request.getRoomId() != null) {
        try {
          Long roomId = Long.parseLong(request.getRoomId());
          return roomService.canRoomAccommodateMoreTenants(roomId);
        } catch (NumberFormatException e) {
          // If roomId is not a number, try to find by property and room number
          if (request.getRoomNumber() != null) {
            var roomOpt = roomService.findRoomByPropertyAndRoomNumber(
                request.getPropertyId(), request.getRoomNumber());
            if (roomOpt.isPresent()) {
              return roomOpt.get().canAccommodateMoreTenants();
            }
          }
          return false;
        }
      }

      return false;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Check if tenant exists by email
   */
  public boolean tenantExistsByEmail(String email) {
    try {
      TenantDetails tenant = getTenantByEmail(email);
      return tenant != null;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Remove tenant from room when they vacate
   */
  public void removeTenantFromRoom(Long tenantId) {
    try {
      Optional<TenantDetails> tenantOpt = getTenantDetailsById(tenantId);
      if (tenantOpt.isPresent()) {
        TenantDetails tenant = tenantOpt.get();
        if (tenant.getRoomId() != null) {
          try {
            Long roomId = Long.parseLong(tenant.getRoomId());
            roomService.removeTenantFromRoom(roomId, tenantId);
            
            // Clear room assignment from tenant details
            tenant.setRoomId(null);
            tenant.setRoomOccupancy(null);
            tenant.setRoomRentAmount(0.0);
            tenantDetailsRepository.save(tenant);
            
          } catch (NumberFormatException e) {
            System.err.println("Invalid room ID format for tenant: " + tenantId);
          }
        }
      }
    } catch (Exception e) {
      System.err.println("Failed to remove tenant from room: " + e.getMessage());
    }
  }

  /**
   * Reassign tenant to a different room
   */
  public boolean reassignTenantToRoom(Long tenantId, Long newRoomId, String newOccupancy) {
    try {
      // First remove tenant from current room
      removeTenantFromRoom(tenantId);
      
      // Validate new room assignment
      if (!roomService.canRoomAccommodateMoreTenants(newRoomId)) {
        return false;
      }
      
      // Assign to new room
      roomService.assignTenantToRoom(newRoomId, tenantId);
      
      // Update tenant details
      Optional<TenantDetails> tenantOpt = getTenantDetailsById(tenantId);
      if (tenantOpt.isPresent()) {
        TenantDetails tenant = tenantOpt.get();
        tenant.setRoomId(newRoomId.toString());
        tenant.setRoomOccupancy(newOccupancy);
        
        // Recalculate rent based on new room
        Optional<com.tribe.onecolive.model.room.Room> roomOpt = roomService.findRoomById(newRoomId);
        if (roomOpt.isPresent()) {
          var room = roomOpt.get();
          Double newRent = calculateRentBasedOnOccupancy(room.getRentAmount(), newOccupancy);
          tenant.setRoomRentAmount(newRent);
          tenant.setTotalPendingAmount(newRent);
        }
        
        tenantDetailsRepository.save(tenant);
        return true;
      }
      
      return false;
    } catch (Exception e) {
      System.err.println("Failed to reassign tenant to room: " + e.getMessage());
      return false;
    }
  }

  /**
   * Calculate rent based on occupancy type
   */
  private Double calculateRentBasedOnOccupancy(Double baseRent, String occupancy) {
    if (baseRent == null || baseRent <= 0) {
      return 0.0;
    }
    
    if (occupancy == null) {
      return baseRent;
    }
    
    switch (occupancy.toLowerCase()) {
      case "single":
      case "1":
        return baseRent; // Full rent for single occupancy
      case "double":
      case "2":
        return baseRent * 0.75; // 75% of base rent for double occupancy
      case "triple":
      case "3":
        return baseRent * 0.6; // 60% of base rent for triple occupancy
      case "quad":
      case "4":
        return baseRent * 0.5; // 50% of base rent for quad occupancy
      default:
        return baseRent;
    }
  }

  /**
   * Assign tenant to a specific room
   */
  public boolean assignTenantToRoom(Long tenantId, Long roomId) {
    try {
      Optional<TenantDetails> tenantOpt = getTenantDetailsById(tenantId);
      if (!tenantOpt.isPresent()) {
        throw new TenantValidationException("Tenant not found with ID: " + tenantId);
      }

      TenantDetails tenant = tenantOpt.get();
      
      // Check if room has capacity
      if (!roomService.canRoomAccommodateMoreTenants(roomId)) {
        throw new RoomValidationException("Room is at full capacity");
      }

      // Check if tenant is already assigned to a room
      if (tenant.getRoomId() != null) {
        throw new TenantValidationException("Tenant is already assigned to a room. Use reassign instead.");
      }

      // Assign tenant to room
      roomService.assignTenantToRoom(roomId, tenantId);
      
      // Update tenant details
      tenant.setRoomId(roomId.toString());
      tenantDetailsRepository.save(tenant);
      
      return true;
    } catch (Exception e) {
      throw new RuntimeException("Failed to assign tenant to room: " + e.getMessage(), e);
    }
  }

  /**
   * Vacate tenant from current room
   */
  public boolean vacateTenantFromRoom(Long tenantId) {
    try {
      Optional<TenantDetails> tenantOpt = getTenantDetailsById(tenantId);
      if (!tenantOpt.isPresent()) {
        throw new TenantValidationException("Tenant not found with ID: " + tenantId);
      }

      TenantDetails tenant = tenantOpt.get();
      
      if (tenant.getRoomId() == null) {
        throw new TenantValidationException("Tenant is not assigned to any room");
      }

      Long roomId = Long.parseLong(tenant.getRoomId());
      
      // Remove tenant from room
      roomService.removeTenantFromRoom(roomId, tenantId);
      
      // Clear room assignment from tenant
      tenant.setRoomId(null);
      tenant.setRoomOccupancy(null);
      tenant.setRoomRentAmount(0.0);
      tenantDetailsRepository.save(tenant);
      
      return true;
    } catch (Exception e) {
      throw new RuntimeException("Failed to vacate tenant from room: " + e.getMessage(), e);
    }
  }

  /**
   * Get tenant's current room assignment details
   */
  public java.util.Map<String, Object> getTenantRoomAssignment(Long tenantId) {
    try {
      Optional<TenantDetails> tenantOpt = getTenantDetailsById(tenantId);
      if (!tenantOpt.isPresent()) {
        throw new TenantValidationException("Tenant not found with ID: " + tenantId);
      }

      TenantDetails tenant = tenantOpt.get();
      
      if (tenant.getRoomId() == null) {
        return java.util.Map.of(
            "tenantId", tenantId,
            "tenantName", tenant.getTenantName(),
            "roomAssigned", false,
            "message", "Tenant is not assigned to any room"
        );
      }

      Long roomId = Long.parseLong(tenant.getRoomId());
      Optional<com.tribe.onecolive.model.room.Room> roomOpt = roomService.findRoomById(roomId);
      
      if (!roomOpt.isPresent()) {
        return java.util.Map.of(
            "tenantId", tenantId,
            "tenantName", tenant.getTenantName(),
            "roomAssigned", false,
            "message", "Room not found"
        );
      }

      com.tribe.onecolive.model.room.Room room = roomOpt.get();
      
      return java.util.Map.of(
          "tenantId", tenantId,
          "tenantName", tenant.getTenantName(),
          "roomAssigned", true,
          "roomId", room.getId(),
          "roomNumber", room.getRoomNumber(),
          "rentAmount", tenant.getRoomRentAmount(),
          "occupancy", tenant.getRoomOccupancy()
      );
    } catch (Exception e) {
      throw new RuntimeException("Failed to get tenant room assignment: " + e.getMessage(), e);
    }
  }

  /**
   * Get all available rooms for tenant assignment
   */
  public java.util.List<java.util.Map<String, Object>> getAvailableRoomsForAssignment(Long propertyId) {
    try {
      List<com.tribe.onecolive.model.room.Room> availableRooms = roomService.getAvailableRoomsByProperty(propertyId);
      
      return availableRooms.stream()
          .filter(room -> room.canAccommodateMoreTenants())
          .map(room -> {
            java.util.Map<String, Object> roomMap = new java.util.HashMap<>();
            roomMap.put("roomId", room.getId());
            roomMap.put("roomNumber", room.getRoomNumber());
            roomMap.put("rentAmount", room.getRentAmount());
            roomMap.put("currentOccupancy", room.getCurrentOccupancy());
            roomMap.put("maxOccupancy", room.getMaxOccupancy());
            roomMap.put("availableSpots", room.getMaxOccupancy() - room.getCurrentOccupancy());
            return roomMap;
          })
          .collect(java.util.stream.Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to get available rooms: " + e.getMessage(), e);
    }
  }

  /**
   * Get comprehensive tenant dashboard data
   */
  public ComprehensiveTenantDashboardResponse getComprehensiveTenantDashboard() {
    ComprehensiveTenantDashboardResponse response = new ComprehensiveTenantDashboardResponse();
    
    try {
      // Get tenant details
      List<TenantDetails> tenants = getTenantDetailsByCurrentUser();
      
      // Convert to TenantResponseDTO list with basic fields only
      List<TenantResponseDTO> tenantDTOs = new ArrayList<>();
      for (TenantDetails tenant : tenants) {
        TenantResponseDTO dto = new TenantResponseDTO();
        dto.setId(tenant.getId());
        dto.setTenantName(tenant.getTenantName());
        dto.setEmail(tenant.getEmail());
        dto.setPhoneNumber(tenant.getMobileNumber());
        dto.setGender(tenant.getGender());
        dto.setOccupation(tenant.getOccupation());
        tenantDTOs.add(dto);
      }
      
      response.setTenants(tenantDTOs);
      
      // Set empty lists for property and room summaries
      response.setPropertySummaries(new ArrayList<>());
      response.setRoomSummaries(new ArrayList<>());
      
      // Calculate basic financial summaries
      Double totalRentCollected = calculateTotalRentCollected(tenants);
      Double totalPendingRent = calculateTotalPendingRent(tenants);
      Map<String, Object> rentSummary = getRentCollectionSummary(tenants);
      
      response.setTotalRentCollected(totalRentCollected);
      response.setTotalPendingRent(totalPendingRent);
      response.setRentCollectionSummary(rentSummary);
      
      // Set summary statistics
      response.setTotalTenants(tenants.size());
      response.setActiveTenantsCount((int) tenants.stream().filter(t -> Boolean.TRUE.equals(t.getIsRentPaid())).count());
      response.setOccupancyRate(75.0); // Mock value for now
      
    } catch (Exception e) {
      System.err.println("Error creating comprehensive tenant dashboard: " + e.getMessage());
      // Return empty response on error
      response = new ComprehensiveTenantDashboardResponse();
      response.setTenants(new ArrayList<>());
      response.setPropertySummaries(new ArrayList<>());
      response.setRoomSummaries(new ArrayList<>());
      response.setTotalTenants(0);
      response.setActiveTenantsCount(0);
      response.setTotalRentCollected(0.0);
      response.setTotalPendingRent(0.0);
      response.setOccupancyRate(0.0);
    }
    
    return response;
  }
  
  private Double calculateTotalRentCollected(List<TenantDetails> tenants) {
    return tenants.stream()
        .filter(tenant -> Boolean.TRUE.equals(tenant.getIsRentPaid()))
        .mapToDouble(tenant -> tenant.getRoomRentAmount() != null ? tenant.getRoomRentAmount() : 0.0)
        .sum();
  }
  
  private Double calculateTotalPendingRent(List<TenantDetails> tenants) {
    return tenants.stream()
        .filter(tenant -> !Boolean.TRUE.equals(tenant.getIsRentPaid()))
        .mapToDouble(tenant -> tenant.getTotalPendingAmount() != null ? tenant.getTotalPendingAmount() : 0.0)
        .sum();
  }
  
  private Map<String, Object> getRentCollectionSummary(List<TenantDetails> tenants) {
    Map<String, Object> summary = new HashMap<>();
    
    long paidCount = tenants.stream().filter(t -> Boolean.TRUE.equals(t.getIsRentPaid())).count();
    long pendingCount = tenants.size() - paidCount;
    
    summary.put("totalTenants", tenants.size());
    summary.put("paidCount", paidCount);
    summary.put("pendingCount", pendingCount);
    summary.put("collectionRate", tenants.size() > 0 ? (double) paidCount / tenants.size() * 100 : 0.0);
    
    return summary;
  }

  /**
   * Upload a tenant image as BLOB and save to TenantImage entity
   *
   * @param file the multipart file to upload
   * @param tenantId the tenant ID to associate the image with
   * @return TenantImageResponse with id, url, and contentType
   * @throws IOException if file processing fails
   */
  @Transactional
  public TenantImageResponse uploadTenantImage(MultipartFile file, Long tenantId) throws IOException {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("File cannot be empty");
    }

    TenantDetails tenant = tenantDetailsRepository.findById(tenantId).orElse(null);
    if (tenant == null) {
      throw new IllegalArgumentException("Tenant not found with id: " + tenantId);
    }

    byte[] imageData = file.getBytes();
    String contentType = file.getContentType();

    TenantImage image =
        new TenantImage(imageData, contentType, tenant.getUserId(), tenant);
    TenantImage savedImage = tenantImageRepository.save(image);

    String url = "/api/files/tenants/image/" + savedImage.getId();

    return new TenantImageResponse(savedImage.getId(), url, contentType);
  }

  /**
   * Get all images for a tenant
   *
   * @param tenantId the tenant ID
   * @return list of TenantImageResponse objects
   */
  public List<TenantImageResponse> getTenantImages(Long tenantId) {
    List<TenantImage> images = tenantImageRepository.findByTenantId(tenantId);
    List<TenantImageResponse> responses = new ArrayList<>();
    for (TenantImage image : images) {
      String url = "/api/files/tenants/image/" + image.getId();
      responses.add(new TenantImageResponse(image.getId(), url, image.getContentType()));
    }
    return responses;
  }

  /**
   * Get image data by image ID for serving
   *
   * @param imageId the image ID
   * @return byte[] image data
   */
  public byte[] getTenantImageData(Long imageId) {
    TenantImage image = tenantImageRepository.findById(imageId).orElse(null);
    if (image == null) {
      return null;
    }
    return image.getImageData();
  }

  /**
   * Get image content type by image ID
   *
   * @param imageId the image ID
   * @return content type string
   */
  public String getTenantImageContentType(Long imageId) {
    TenantImage image = tenantImageRepository.findById(imageId).orElse(null);
    if (image == null) {
      return null;
    }
    return image.getContentType();
  }
}
