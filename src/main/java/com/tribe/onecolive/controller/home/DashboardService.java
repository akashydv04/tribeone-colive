package com.tribe.onecolive.controller.home;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequestRepository;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.tenant.TenantComplaintRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    @Autowired
    private TenantComplaintRepository tenantComplaintRepository;

    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private RentRepository rentRepository;

    // Method to fetch dashboard data
    public TenantDashboardResponse getTenantDashboardResponse(Long tenantId) {
        // Get tenant details
        TenantDashboardResponse response = new TenantDashboardResponse();
        response.setPendingComplaintCount(tenantComplaintRepository.countByTenantIdAndComplaintStatus(tenantId, "Pending"));
        response.setPendingRequestCount(serviceRequestRepository.countByTenantIdAndStatus(tenantId, "Pending"));
        TenantDetails tenantDetails = tenantRepository.findById(tenantId).get();
        response.setPendingRentAmount(tenantDetails.getTotalPendingAmount());
        boolean isRentPaid = false;
        List<Rent> rentList = rentRepository.findByTenantId(tenantId);
        String currentMonth = Utils.getCurrentMonthName();

        Long rentId = 0L;
        boolean isRentFounded = false;
        if (rentList != null && !rentList.isEmpty()) {
            for (Rent rent : rentList) {
                if(rent.getNotes().contains(currentMonth)) {
                    rentId = rent.getId();
                    isRentPaid = rent.getIsPaid();
                    response.setRentPaid(isRentPaid);
                    isRentFounded = true;
                    break;
                }
            }
        }
        response.setRentPaid(isRentPaid);
        if (!isRentPaid && !isRentFounded) {
            Rent rent = new Rent();
            rent.setId(rentId);
            rent.setTenant(tenantDetails);
            rent.setRentAmount(tenantDetails.getRoomRentAmount());
            double amount = tenantDetails.getTotalPendingAmount() + tenantDetails.getRoomRentAmount();
            response.setPendingRentAmount(amount);
            tenantDetails.setTotalPendingAmount(amount);
            rent.setAmount(amount);
            rent.setDueDate(Utils.getPaymentDueDate());
            rent.setIsPaid(false);
            rent.setNotes(currentMonth+" rent");
            rentRepository.save(rent);
            tenantRepository.save(tenantDetails);
        }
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
        
        return response;  // Return the dashboard data as a response object
    }
    
}
