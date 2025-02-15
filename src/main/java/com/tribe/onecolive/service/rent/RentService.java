package com.tribe.onecolive.service.rent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.controller.property_owner.PropertyOwnerTransactionRepository;
import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.controller.rent.RentRequestDTO;
import com.tribe.onecolive.exception.ResourceNotFoundException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property_owner.PropertyOwnerTransactionRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

import java.util.List;

@Service
public class RentService {
    @Autowired
    private RentRepository rentRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private PropertyOwnerTransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    public Rent addRent(RentRequestDTO request) {
        TenantDetails tenant = tenantRepository.findById(request.getTenantId())
            .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + request.getTenantId()));

        // Create Rent object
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
        List<Rent> rentList = rentRepository.findByTenantId(request.getTenantId());
        String currentMonth = Utils.getCurrentMonthName();
        if (rentList != null && !rentList.isEmpty()) {
            for (Rent r : rentList) {
                if (r.getNotes().contains(currentMonth) && !r.getIsPaid()) {
                    rent.setId(r.getId());
                    break;
                }
            }
        }

        tenant.setIsRentPaid(true);
        double amount = tenant.getTotalPendingAmount() - request.getAmount();
        tenant.setTotalPendingAmount(amount);
        tenantRepository.save(tenant);

        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        // Save Rent
        PropertyOwnerTransactionRequest transactionRequest = new PropertyOwnerTransactionRequest();
        transactionRequest.setTenantId(request.getTenantId());
        transactionRequest.setAmount(request.getAmount());
        transactionRequest.setTransactionDate(request.getPaymentDate());
        transactionRequest.setTransactionStatus("PAID");
        transactionRequest.setPaymentId(request.getPaymentId());
        transactionRequest.setPropertyId(user.getId());
        transactionRequest.setPropertyOwnerId(user.getId());
        transactionRequest.setTenantId(tenant.getId());
        return rentRepository.save(rent);
    }

    public Rent updateRent(Long id, Rent updatedRent) {
        Rent rent = rentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rent record not found"));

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
        rentRepository.deleteById(id);
    }

    public List<Rent> getRentByTenant(Long tenantId) {
        return rentRepository.findByTenantId(tenantId);
    }
}

