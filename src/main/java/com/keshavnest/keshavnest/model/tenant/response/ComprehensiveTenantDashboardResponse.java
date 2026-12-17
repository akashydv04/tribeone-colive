package com.keshavnest.keshavnest.model.tenant.response;

import com.keshavnest.keshavnest.model.property.v2.PropertyResponseDTO;
import com.keshavnest.keshavnest.model.room.v2.RoomResponseDTO;
import com.keshavnest.keshavnest.model.tenant.v2.TenantResponseDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ComprehensiveTenantDashboardResponse {
  
  // Tenant basic information
  private Long tenantId;
  private String tenantName;
  private String email;
  private String phoneNumber;
  private LocalDate moveInDate;
  private String tenantStatus;
  
  // Property information
  private PropertyResponseDTO property;
  
  // Room information
  private RoomResponseDTO room;
  
  // Rent and payment information
  private RentSummary rentSummary;
  
  // Dashboard statistics
  private DashboardStats dashboardStats;
  
  // Recent activities
  private List<RecentActivity> recentActivities;
  
  // Additional collections for comprehensive dashboard
  private List<TenantResponseDTO> tenants;
  private List<PropertyResponseDTO> propertyDetails;
  private List<PropertyResponseDTO> propertySummaries;
  private List<RoomResponseDTO> roomDetails;
  private List<RoomResponseDTO> roomSummaries;
  private Map<String, Object> rentCollectionSummary;
  
  // Summary statistics
  private Integer totalTenants;
  private Integer activeTenantsCount;
  private Double totalRentCollected;
  private Double totalPendingRent;
  private Double occupancyRate;
  
  // Constructors
  public ComprehensiveTenantDashboardResponse() {}
  
  // Getters and Setters
  public Long getTenantId() {
    return tenantId;
  }
  
  public void setTenantId(Long tenantId) {
    this.tenantId = tenantId;
  }
  
  public String getTenantName() {
    return tenantName;
  }
  
  public void setTenantName(String tenantName) {
    this.tenantName = tenantName;
  }
  
  public String getEmail() {
    return email;
  }
  
  public void setEmail(String email) {
    this.email = email;
  }
  
  public String getPhoneNumber() {
    return phoneNumber;
  }
  
  public void setPhoneNumber(String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }
  
  public LocalDate getMoveInDate() {
    return moveInDate;
  }
  
  public void setMoveInDate(LocalDate moveInDate) {
    this.moveInDate = moveInDate;
  }
  
  public String getTenantStatus() {
    return tenantStatus;
  }
  
  public void setTenantStatus(String tenantStatus) {
    this.tenantStatus = tenantStatus;
  }
  
  public PropertyResponseDTO getProperty() {
    return property;
  }
  
  public void setProperty(PropertyResponseDTO property) {
    this.property = property;
  }
  
  public RoomResponseDTO getRoom() {
    return room;
  }
  
  public void setRoom(RoomResponseDTO room) {
    this.room = room;
  }
  
  public RentSummary getRentSummary() {
    return rentSummary;
  }
  
  public void setRentSummary(RentSummary rentSummary) {
    this.rentSummary = rentSummary;
  }
  
  public DashboardStats getDashboardStats() {
    return dashboardStats;
  }
  
  public void setDashboardStats(DashboardStats dashboardStats) {
    this.dashboardStats = dashboardStats;
  }
  
  public List<RecentActivity> getRecentActivities() {
    return recentActivities;
  }
  
  public void setRecentActivities(List<RecentActivity> recentActivities) {
    this.recentActivities = recentActivities;
  }
  
  public List<TenantResponseDTO> getTenants() {
    return tenants;
  }
  
  public void setTenants(List<TenantResponseDTO> tenants) {
    this.tenants = tenants;
  }
  
  public List<PropertyResponseDTO> getPropertyDetails() {
    return propertyDetails;
  }
  
  public void setPropertyDetails(List<PropertyResponseDTO> propertyDetails) {
    this.propertyDetails = propertyDetails;
  }
  
  public List<PropertyResponseDTO> getPropertySummaries() {
    return propertySummaries;
  }
  
  public void setPropertySummaries(List<PropertyResponseDTO> propertySummaries) {
    this.propertySummaries = propertySummaries;
  }
  
  public List<RoomResponseDTO> getRoomDetails() {
    return roomDetails;
  }
  
  public void setRoomDetails(List<RoomResponseDTO> roomDetails) {
    this.roomDetails = roomDetails;
  }
  
  public List<RoomResponseDTO> getRoomSummaries() {
    return roomSummaries;
  }
  
  public void setRoomSummaries(List<RoomResponseDTO> roomSummaries) {
    this.roomSummaries = roomSummaries;
  }
  
  public Map<String, Object> getRentCollectionSummary() {
    return rentCollectionSummary;
  }
  
  public void setRentCollectionSummary(Map<String, Object> rentCollectionSummary) {
    this.rentCollectionSummary = rentCollectionSummary;
  }
  
  public Integer getTotalTenants() {
    return totalTenants;
  }
  
  public void setTotalTenants(Integer totalTenants) {
    this.totalTenants = totalTenants;
  }
  
  public Integer getActiveTenantsCount() {
    return activeTenantsCount;
  }
  
  public void setActiveTenantsCount(Integer activeTenantsCount) {
    this.activeTenantsCount = activeTenantsCount;
  }
  
  public Double getTotalRentCollected() {
    return totalRentCollected;
  }
  
  public void setTotalRentCollected(Double totalRentCollected) {
    this.totalRentCollected = totalRentCollected;
  }
  
  public Double getTotalPendingRent() {
    return totalPendingRent;
  }
  
  public void setTotalPendingRent(Double totalPendingRent) {
    this.totalPendingRent = totalPendingRent;
  }
  
  public Double getOccupancyRate() {
    return occupancyRate;
  }
  
  public void setOccupancyRate(Double occupancyRate) {
    this.occupancyRate = occupancyRate;
  }
  
  // Inner classes for structured data
  public static class RentSummary {
    private Double currentMonthRent;
    private Double totalPendingAmount;
    private Boolean isCurrentMonthPaid;
    private String paymentDueDate;
    private Double securityDeposit;
    private List<Map<String, Object>> recentPayments;
    private List<Map<String, Object>> upcomingPayments;
    
    // Getters and Setters
    public Double getCurrentMonthRent() {
      return currentMonthRent;
    }
    
    public void setCurrentMonthRent(Double currentMonthRent) {
      this.currentMonthRent = currentMonthRent;
    }
    
    public Double getTotalPendingAmount() {
      return totalPendingAmount;
    }
    
    public void setTotalPendingAmount(Double totalPendingAmount) {
      this.totalPendingAmount = totalPendingAmount;
    }
    
    public Boolean getIsCurrentMonthPaid() {
      return isCurrentMonthPaid;
    }
    
    public void setIsCurrentMonthPaid(Boolean isCurrentMonthPaid) {
      this.isCurrentMonthPaid = isCurrentMonthPaid;
    }
    
    public String getPaymentDueDate() {
      return paymentDueDate;
    }
    
    public void setPaymentDueDate(String paymentDueDate) {
      this.paymentDueDate = paymentDueDate;
    }
    
    public Double getSecurityDeposit() {
      return securityDeposit;
    }
    
    public void setSecurityDeposit(Double securityDeposit) {
      this.securityDeposit = securityDeposit;
    }
    
    public List<Map<String, Object>> getRecentPayments() {
      return recentPayments;
    }
    
    public void setRecentPayments(List<Map<String, Object>> recentPayments) {
      this.recentPayments = recentPayments;
    }
    
    public List<Map<String, Object>> getUpcomingPayments() {
      return upcomingPayments;
    }
    
    public void setUpcomingPayments(List<Map<String, Object>> upcomingPayments) {
      this.upcomingPayments = upcomingPayments;
    }
  }
  
  public static class DashboardStats {
    private Long pendingComplaintCount;
    private Long pendingServiceRequestCount;
    private Integer daysInProperty;
    private Double totalAmountPaid;
    private Integer totalPaymentsMade;
    private String paymentStatus;
    
    // Getters and Setters
    public Long getPendingComplaintCount() {
      return pendingComplaintCount;
    }
    
    public void setPendingComplaintCount(Long pendingComplaintCount) {
      this.pendingComplaintCount = pendingComplaintCount;
    }
    
    public Long getPendingServiceRequestCount() {
      return pendingServiceRequestCount;
    }
    
    public void setPendingServiceRequestCount(Long pendingServiceRequestCount) {
      this.pendingServiceRequestCount = pendingServiceRequestCount;
    }
    
    public Integer getDaysInProperty() {
      return daysInProperty;
    }
    
    public void setDaysInProperty(Integer daysInProperty) {
      this.daysInProperty = daysInProperty;
    }
    
    public Double getTotalAmountPaid() {
      return totalAmountPaid;
    }
    
    public void setTotalAmountPaid(Double totalAmountPaid) {
      this.totalAmountPaid = totalAmountPaid;
    }
    
    public Integer getTotalPaymentsMade() {
      return totalPaymentsMade;
    }
    
    public void setTotalPaymentsMade(Integer totalPaymentsMade) {
      this.totalPaymentsMade = totalPaymentsMade;
    }
    
    public String getPaymentStatus() {
      return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
      this.paymentStatus = paymentStatus;
    }
  }
  
  public static class RecentActivity {
    private String activityType;
    private String description;
    private LocalDateTime timestamp;
    private String status;
    
    public RecentActivity() {}
    
    public RecentActivity(String activityType, String description, LocalDateTime timestamp, String status) {
      this.activityType = activityType;
      this.description = description;
      this.timestamp = timestamp;
      this.status = status;
    }
    
    // Getters and Setters
    public String getActivityType() {
      return activityType;
    }
    
    public void setActivityType(String activityType) {
      this.activityType = activityType;
    }
    
    public String getDescription() {
      return description;
    }
    
    public void setDescription(String description) {
      this.description = description;
    }
    
    public LocalDateTime getTimestamp() {
      return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
      this.timestamp = timestamp;
    }
    
    public String getStatus() {
      return status;
    }
    
    public void setStatus(String status) {
      this.status = status;
    }
  }
}