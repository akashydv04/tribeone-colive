package com.tribe.onecolive.service.rent;

import com.tribe.onecolive.controller.property_owner.PropertyOwnerTransactionRepository;
import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.controller.rent.RentRequestDTO;
import com.tribe.onecolive.exception.ResourceNotFoundException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property_owner.PropertyOwnerTransactionDetails;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;
import com.tribe.onecolive.service.InvoiceService;
import java.time.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RentService {
  @Autowired private RentRepository rentRepository;
  @Autowired private TenantRepository tenantRepository;
  @Autowired private PropertyOwnerTransactionRepository transactionRepository;
  @Autowired private UserRepository userRepository;
  @Autowired private com.tribe.onecolive.service.room.RoomService roomService;
  @Autowired private com.tribe.onecolive.controller.property.PropertyRepository propertyRepository;
  @Autowired private InvoiceService invoiceService;

  public Rent addRent(RentRequestDTO request) {
    try {
      validateRentRequest(request);
      TenantDetails tenant = tenantRepository.findById(request.getTenantId())
          .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + request.getTenantId()));
      
      Rent rent = createRentObject(request, tenant);
      updateRentIdIfExisting(rent, request);
      
      Rent savedRent = rentRepository.save(rent);

      if (Boolean.TRUE.equals(request.getIsPaid())) {
        updateTenantDetails(tenant, request.getAmount());

        // Generate invoice automatically after saving rent so rent_id is persisted
        try {
          com.tribe.onecolive.model.invoice.Invoice invoice =
              invoiceService.createInvoice(savedRent, tenant);
          invoiceService.generatePDFInvoice(invoice);
        } catch (Exception e) {
          System.err.println("Error generating invoice for rent payment: " + e.getMessage());
          // Don't fail the rent payment if invoice generation fails
        }
      } else {
        tenant.setTotalPendingAmount(tenant.getTotalPendingAmount() + request.getAmount());
        tenant.setIsRentPaid(false);
        tenantRepository.save(tenant);
      }

      createTransactionRecord(tenant, request);
      return savedRent;
    } catch (ResourceNotFoundException e) {
      throw e; // Re-throw ResourceNotFoundException directly
    } catch (IllegalArgumentException e) {
      throw e; // Re-throw IllegalArgumentException directly for validation errors
    } catch (Exception e) {
      throw new RuntimeException("Error adding rent: " + e.getMessage(), e);
    }
  }

  /**
   * Automated rent generation - runs monthly on the 1st day
   */
  @Scheduled(cron = "0 0 0 1 * ?")
  @Transactional
  public void generateMonthlyRentForAllTenants() {
    try {
      List<TenantDetails> activeTenants = tenantRepository.findAll().stream()
          .filter(tenant -> tenant.getRoomId() != null && !tenant.getRoomId().isEmpty())
          .collect(Collectors.toList());

      YearMonth currentMonth = YearMonth.now();
      
      for (TenantDetails tenant : activeTenants) {
        generateRentForTenant(tenant, currentMonth);
      }
      
      System.out.println("Monthly rent generated for " + activeTenants.size() + " tenants");
    } catch (Exception e) {
      System.err.println("Error generating monthly rent: " + e.getMessage());
    }
  }

  /**
   * Generate rent for a specific tenant for a given month
   */
  public void generateRentForTenant(TenantDetails tenant, YearMonth month) {
    try {
      String monthKey = "Monthly rent for " + month.toString();
      List<Rent> existingRents = rentRepository.findByTenantId(tenant.getId());
      
      boolean rentExists = existingRents.stream()
          .anyMatch(rent -> rent.getNotes() != null && rent.getNotes().contains(month.toString()));
      
      if (rentExists) {
        return;
      }

      Double rentAmount = calculateTenantRent(tenant);
      
      Rent rent = new Rent();
      rent.setTenant(tenant);
      rent.setAmount(rentAmount);
      rent.setRentAmount(rentAmount);
      rent.setNotes(monthKey);
      rent.setIsPaid(false);
      rent.setDueDate(month.atDay(5).toString());
      
      rentRepository.save(rent);
      
      tenant.setTotalPendingAmount(tenant.getTotalPendingAmount() + rentAmount);
      tenant.setIsRentPaid(false);
      tenantRepository.save(tenant);
      
    } catch (Exception e) {
      System.err.println("Error generating rent for tenant " + tenant.getId() + ": " + e.getMessage());
    }
  }

  /**
   * Calculate rent amount for a tenant based on room and occupancy
   */
  private Double calculateTenantRent(TenantDetails tenant) {
    try {
      if (tenant.getRoomId() == null || tenant.getRoomId().isEmpty()) {
        return 0.0;
      }
      
      Long roomId = Long.parseLong(tenant.getRoomId());
      Optional<com.tribe.onecolive.model.room.Room> roomOpt = roomService.findRoomById(roomId);
      
      if (roomOpt.isPresent()) {
        com.tribe.onecolive.model.room.Room room = roomOpt.get();
        
        if (room.getProperty() != null) {
          return calculateComprehensiveRent(roomId, room.getProperty().getId(), room.getCurrentOccupancy());
        } else {
          return room.getRentAmount() / Math.max(1, room.getCurrentOccupancy());
        }
      }
      
      return tenant.getRoomRentAmount() != null ? tenant.getRoomRentAmount() : 0.0;
      
    } catch (Exception e) {
      System.err.println("Error calculating rent for tenant " + tenant.getId() + ": " + e.getMessage());
      return tenant.getRoomRentAmount() != null ? tenant.getRoomRentAmount() : 0.0;
    }
  }

  /**
   * Payment reminder system - runs weekly on Mondays
   */
  @Scheduled(cron = "0 0 9 * * MON")
  public void sendPaymentReminders() {
    try {
      List<TenantDetails> tenantsWithPendingRent = tenantRepository.findAll().stream()
          .filter(tenant -> tenant.getTotalPendingAmount() > 0)
          .collect(Collectors.toList());

      for (TenantDetails tenant : tenantsWithPendingRent) {
        sendPaymentReminder(tenant);
      }
      
      System.out.println("Payment reminders sent to " + tenantsWithPendingRent.size() + " tenants");
    } catch (Exception e) {
      System.err.println("Error sending payment reminders: " + e.getMessage());
    }
  }

  private void sendPaymentReminder(TenantDetails tenant) {
    try {
      System.out.println("Payment reminder sent to tenant: " + tenant.getTenantName() + 
                        " (ID: " + tenant.getId() + ") - Pending amount: ₹" + tenant.getTotalPendingAmount());
    } catch (Exception e) {
      System.err.println("Error sending reminder to tenant " + tenant.getId() + ": " + e.getMessage());
    }
  }

  /**
   * Get payment tracking dashboard data
   */
  public Map<String, Object> getPaymentTrackingDashboard() {
    try {
      List<TenantDetails> allTenants = tenantRepository.findAll();
      List<Rent> allRents = rentRepository.findAll();
      
      double totalPendingAmount = allTenants.stream()
          .mapToDouble(tenant -> tenant.getTotalPendingAmount())
          .sum();
      
      double totalCollectedThisMonth = allRents.stream()
          .filter(rent -> rent.getIsPaid() && 
                         rent.getPaymentDate() != null &&
                         rent.getPaymentDate().startsWith(String.valueOf(LocalDate.now().getYear()) + "-" + 
                                                          String.format("%02d", LocalDate.now().getMonthValue())))
          .mapToDouble(Rent::getAmount)
          .sum();
      
      long tenantsWithPendingRent = allTenants.stream()
          .filter(tenant -> tenant.getTotalPendingAmount() > 0)
          .count();
      
      long totalActiveTenants = allTenants.stream()
          .filter(tenant -> tenant.getRoomId() != null && !tenant.getRoomId().isEmpty())
          .count();
      
      Map<String, Object> dashboard = new HashMap<>();
      dashboard.put("totalPendingAmount", totalPendingAmount);
      dashboard.put("totalCollectedThisMonth", totalCollectedThisMonth);
      dashboard.put("tenantsWithPendingRent", tenantsWithPendingRent);
      dashboard.put("totalActiveTenants", totalActiveTenants);
      dashboard.put("collectionRate", totalActiveTenants > 0 ? 
                   ((totalActiveTenants - tenantsWithPendingRent) * 100.0 / totalActiveTenants) : 0.0);
      
      return dashboard;
      
    } catch (Exception e) {
      throw new RuntimeException("Error generating payment tracking dashboard: " + e.getMessage(), e);
    }
  }

  private void validateRentRequest(RentRequestDTO request) {
    if (request.getTenantId() == null) {
      throw new IllegalArgumentException("Tenant ID is required");
    }
    if (request.getAmount() == null || request.getAmount() <= 0) {
      throw new IllegalArgumentException("Valid amount is required");
    }
  }

  private Rent createRentObject(RentRequestDTO request, TenantDetails tenant) {
    Rent rent = new Rent();
    rent.setTenant(tenant);
    rent.setAmount(request.getAmount());
    rent.setRentAmount(tenant.getRoomRentAmount());
    rent.setDueDate(request.getDueDate());
    rent.setPaymentDate(request.getPaymentDate());
    rent.setIsPaid(request.getIsPaid());
    rent.setNotes(request.getNotes());
    rent.setPaymentId(request.getPaymentId());
    rent.setOrderId(request.getOrderId());
    return rent;
  }

  private void updateRentIdIfExisting(Rent rent, RentRequestDTO request) {
    List<Rent> existingRents = rentRepository.findByTenantId(request.getTenantId());
    for (Rent existingRent : existingRents) {
      if (existingRent.getNotes() != null
          && existingRent.getNotes().equals(request.getNotes())
          && !Boolean.TRUE.equals(existingRent.getIsPaid())) {
        rent.setId(existingRent.getId());
        break;
      }
    }
  }

  private void updateTenantDetails(TenantDetails tenant, Double amount) {
    tenant.setTotalPendingAmount(Math.max(0, tenant.getTotalPendingAmount() - amount));
    if (tenant.getTotalPendingAmount() == 0) {
      tenant.setIsRentPaid(true);
    }
    tenantRepository.save(tenant);
  }

  private void createTransactionRecord(TenantDetails tenant, RentRequestDTO request) {
    if (request.getIsPaid() != null && request.getIsPaid()) {
      PropertyOwnerTransactionDetails transaction = new PropertyOwnerTransactionDetails();
      transaction.setTenantId(tenant.getId());
      transaction.setAmount(request.getAmount());
      transaction.setTransactionStatus("RENT_PAYMENT");
      transaction.setTransactionDate(LocalDateTime.now().toString());
      transaction.setPaymentId(request.getPaymentId());
      transactionRepository.save(transaction);
    }
  }

  public Rent updateRent(Long id, Rent updatedRent) {
    Rent rent = rentRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Rent record not found with id: " + id));

    rent.setAmount(updatedRent.getAmount());
    rent.setDueDate(updatedRent.getDueDate());
    rent.setPaymentDate(updatedRent.getPaymentDate());
    rent.setIsPaid(updatedRent.getIsPaid());
    rent.setNotes(updatedRent.getNotes());
    rent.setPaymentId(updatedRent.getPaymentId());
    rent.setOrderId(updatedRent.getOrderId());

    return rentRepository.save(rent);
  }

  public void deleteRent(Long id) {
    if (!rentRepository.existsById(id)) {
      throw new ResourceNotFoundException("Rent record not found with id: " + id);
    }
    rentRepository.deleteById(id);
  }

  public List<Rent> getRentByTenant(Long tenantId) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    if (user == null) {
      throw new IllegalArgumentException("User not authenticated");
    }

    List<Rent> existingRents = rentRepository.findByTenantId(tenantId);
    Map<String, Rent> rentMap = new HashMap<>();

    for (Rent rent : existingRents) {
      if (rent.getNotes() != null) {
        String noteMonth = rent.getNotes().replace("rent", "").trim().toLowerCase();
        rentMap.put(noteMonth, rent);
      }
    }

    TenantDetails tenant = tenantRepository.findById(tenantId)
        .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + tenantId));

    String onboardingDateStr = "";
    String loggedInRole = user.getLoggedInRole() != null ? user.getLoggedInRole() : "";
    if (!loggedInRole.equalsIgnoreCase("property_owner")) {
      onboardingDateStr = user.dateOfOnboarding();
    } else {
      Optional<User> tenantUser = userRepository.findByEmail(tenant.getEmail());
      if (tenantUser.isPresent()) {
        onboardingDateStr = tenantUser.get().dateOfOnboarding();
      }
    }

    if (onboardingDateStr == null || onboardingDateStr.length() < 7) {
      throw new IllegalArgumentException("Invalid onboarding date format");
    }

    YearMonth start = YearMonth.parse(onboardingDateStr.substring(0, 7));
    return generateRentRecordsForTenant(tenant, start, rentMap);
  }

  public void initializeRentRecordsForNewTenant(Long tenantId) {
    TenantDetails tenant = tenantRepository.findById(tenantId)
        .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + tenantId));

    Optional<User> tenantUser = userRepository.findByEmail(tenant.getEmail());
    if (tenantUser.isEmpty()) {
      throw new IllegalArgumentException("User not found for tenant email: " + tenant.getEmail());
    }

    String onboardingDateStr = tenantUser.get().dateOfOnboarding();
    if (onboardingDateStr == null || onboardingDateStr.length() < 7) {
      throw new IllegalArgumentException("Invalid onboarding date format");
    }

    YearMonth start = YearMonth.parse(onboardingDateStr.substring(0, 7));
    generateRentRecordsForTenant(tenant, start, new HashMap<>());
  }

  private List<Rent> generateRentRecordsForTenant(TenantDetails tenant, YearMonth start, Map<String, Rent> rentMap) {
    List<Rent> rentRecords = new ArrayList<>();
    YearMonth current = start;
    YearMonth now = YearMonth.now();
    Double totalPendingAmount = 0.0;

    while (!current.isAfter(now)) {
      String monthKey = current.getMonth().name().toLowerCase() + " " + current.getYear();
      Rent rent = rentMap.get(monthKey);

      if (rent == null) {
        rent = new Rent();
        rent.setTenant(tenant);
        rent.setAmount(tenant.getRoomRentAmount());
        rent.setRentAmount(tenant.getRoomRentAmount());
        rent.setNotes(current.getMonth().name() + " " + current.getYear() + " rent");
        rent.setDueDate(current.atDay(5).toString());
        rent.setIsPaid(false);
        totalPendingAmount += tenant.getRoomRentAmount();
      } else if (!Boolean.TRUE.equals(rent.getIsPaid())) {
        totalPendingAmount += rent.getAmount() != null ? rent.getAmount() : 0.0;
      }

      rentRecords.add(rent);
      current = current.plusMonths(1);
    }

    if (totalPendingAmount > 0) {
      tenant.setTotalPendingAmount(totalPendingAmount);
      tenant.setIsRentPaid(false);
      tenantRepository.save(tenant);
    }

    return rentRecords;
  }

  public Double calculateComprehensiveRent(Long roomId, Long propertyId, int currentOccupancy) {
    try {
      var roomOpt = roomService.findRoomById(roomId);
      if (roomOpt.isEmpty()) {
        throw new IllegalArgumentException("Room not found with ID: " + roomId);
      }
      
      var room = roomOpt.get();
      Double baseRent = room.getRentAmount();
      
      if (baseRent == null || baseRent <= 0) {
        throw new IllegalArgumentException("Invalid base rent amount for room");
      }
      
      Double roomTypeMultiplier = getRoomTypeMultiplier(room.getRoomType());
      Double occupancyMultiplier = getOccupancyMultiplier(room.getRoomType(), currentOccupancy);
      Double propertyMultiplier = getPropertyPricingMultiplier(propertyId);
      Double seasonalMultiplier = getSeasonalMultiplier();
      
      Double finalRent = baseRent * roomTypeMultiplier * occupancyMultiplier * propertyMultiplier * seasonalMultiplier;
      
      return Math.round(finalRent * 100.0) / 100.0;
      
    } catch (Exception e) {
      throw new RuntimeException("Error calculating comprehensive rent: " + e.getMessage(), e);
    }
  }

  private Double getRoomTypeMultiplier(com.tribe.onecolive.model.room.RoomType roomType) {
    if (roomType == null) {
      return 1.0;
    }
    
    switch (roomType) {
      case SINGLE:
        return 1.2;
      case DOUBLE:
        return 1.0;
      default:
        return 1.0;
    }
  }

  private Double getOccupancyMultiplier(com.tribe.onecolive.model.room.RoomType roomType, int currentOccupancy) {
    if (roomType == null || currentOccupancy <= 0) {
      return 1.0;
    }
    
    switch (roomType) {
      case SINGLE:
        return currentOccupancy == 1 ? 1.0 : 0.8;
      case DOUBLE:
        if (currentOccupancy == 1) {
          return 1.3;
        } else if (currentOccupancy == 2) {
          return 1.0;
        } else {
          return 0.9;
        }
      default:
        return 1.0 / Math.max(1, currentOccupancy);
    }
  }

  private Double getPropertyPricingMultiplier(Long propertyId) {
    try {
      var propertyOpt = propertyRepository.findById(propertyId);
      if (propertyOpt.isEmpty()) {
        return 1.0;
      }
      
      var property = propertyOpt.get();
      String location = property.getPropertyLocation();
      
      if (location == null) {
        return 1.0;
      }
      
      location = location.toLowerCase();
      if (location.contains("prime") || location.contains("central") || location.contains("downtown")) {
        return 1.3;
      } else if (location.contains("suburb") || location.contains("outskirt")) {
        return 0.9;
      } else {
        return 1.0;
      }
      
    } catch (Exception e) {
      System.err.println("Error getting property pricing multiplier: " + e.getMessage());
      return 1.0;
    }
  }

  private Double getSeasonalMultiplier() {
    Month currentMonth = LocalDate.now().getMonth();
    
    switch (currentMonth) {
      case JUNE:
      case JULY:
      case AUGUST:
        return 1.1;
      case DECEMBER:
      case JANUARY:
        return 0.95;
      default:
        return 1.0;
    }
  }

  public void updateTenantRentWithComprehensiveCalculation(Long tenantId) {
    try {
      TenantDetails tenant = tenantRepository.findById(tenantId)
          .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + tenantId));
      
      if (tenant.getRoomId() == null) {
        throw new IllegalArgumentException("Tenant is not assigned to any room");
      }
      
      Long roomId = Long.parseLong(tenant.getRoomId());
      var roomOpt = roomService.findRoomById(roomId);
      
      if (roomOpt.isEmpty()) {
        throw new IllegalArgumentException("Room not found for tenant");
      }
      
      var room = roomOpt.get();
      Long propertyId = room.getProperty().getId();
      int currentOccupancy = room.getCurrentOccupancy();
      
      Double newRent = calculateComprehensiveRent(roomId, propertyId, currentOccupancy);
      
      tenant.setRoomRentAmount(newRent);
      tenantRepository.save(tenant);
      
    } catch (Exception e) {
      throw new RuntimeException("Error updating tenant rent: " + e.getMessage(), e);
    }
  }
}
