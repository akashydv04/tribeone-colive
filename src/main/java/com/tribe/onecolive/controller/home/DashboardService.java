package com.tribe.onecolive.controller.home;

import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequestRepository;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.tenant.TenantComplaintRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

  @Autowired private TenantComplaintRepository tenantComplaintRepository;

  @Autowired private ServiceRequestRepository serviceRequestRepository;

  @Autowired private TenantRepository tenantRepository;

  @Autowired private RentRepository rentRepository;

  // Method to fetch dashboard data
  public TenantDashboardResponse getTenantDashboardResponse(Long tenantId) {
    // Get tenant details
    TenantDashboardResponse response = new TenantDashboardResponse();
    response.setPendingComplaintCount(
        tenantComplaintRepository.countByTenantIdAndComplaintStatus(tenantId, "Pending"));
    response.setPendingRequestCount(
        serviceRequestRepository.countByTenantIdAndStatus(tenantId, "Pending"));
    TenantDetails tenantDetails =
        tenantRepository
            .findById(tenantId)
            .orElseThrow(() -> new IllegalArgumentException("Tenant not found with id: " + tenantId));
    response.setPendingRentAmount(tenantDetails.getTotalPendingAmount());
    boolean isRentPaid = false;
    List<Rent> rentList = rentRepository.findByTenantId(tenantId);
    String currentMonth = Utils.getCurrentMonthAndYear();

    boolean isRentFounded = false;
    if (rentList != null && !rentList.isEmpty()) {
      for (Rent rent : rentList) {
        if (rent != null && rent.getNotes() != null && rent.getNotes().contains(currentMonth)) {
          isRentPaid = Boolean.TRUE.equals(rent.getIsPaid());
          response.setRentPaid(isRentPaid);
          isRentFounded = true;
          break;
        }
      }
    }
    response.setRentPaid(isRentPaid);

    // NOTE: Data mutation removed from GET endpoint.
    // Previously this block saved new Rent/Tenant records during a GET request,
    // which caused unintended side effects. Rent creation should be handled via
    // a dedicated POST endpoint or background task instead.

    if (isRentPaid) {
      response.setPaymentDueDate("");
    } else {
      LocalDate now = LocalDate.now();
      LocalDate fifth = now.withDayOfMonth(5);
      LocalDate seventh = now.withDayOfMonth(7);
      if (now.isBefore(fifth)) {
        response.setPaymentDueDate(fifth.toString());
      } else if (now.isBefore(seventh)) {
        response.setPaymentDueDate(seventh.toString());
      } else {
        response.setPaymentDueDate(now.plusMonths(1).withDayOfMonth(5).toString());
      }
    }
    return response; // Return the dashboard data as a response object
  }
}
