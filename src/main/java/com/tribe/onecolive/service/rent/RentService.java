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
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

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
        if (rentList != null && !rentList.isEmpty()) {
            for (Rent r : rentList) {
                if (r.getNotes().contains(request.getNotes()) && !r.getIsPaid()) {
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
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        if (user == null) {
            return null;
        }

        List<Rent> existingRents = rentRepository.findByTenantId(tenantId);
        Map<String, Rent> rentMap = new HashMap<>();
        
        for (Rent rent : existingRents) {
            String noteMonth = rent.getNotes().replace("rent", "").trim().toLowerCase();
            rentMap.put(noteMonth, rent);
        }

        TenantDetails tenant = tenantRepository.findById(tenantId)
            .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + tenantId));

        String onboardingDateStr = ""; // Format: yyyy-MM-dd
        if(!user.getLoggedInRole().equalsIgnoreCase("property_owner")){
            onboardingDateStr = user.dateOfOnboarding();
        }
        else{
            Optional<User> tenantUser = userRepository.findByEmail(tenant.getEmail());
            if(tenantUser.isPresent()){
                onboardingDateStr = tenantUser.get().dateOfOnboarding();
            }
        }
        YearMonth start = YearMonth.parse(onboardingDateStr.substring(0, 7));
        YearMonth end = YearMonth.now();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
        List<Rent> finalRentList = new ArrayList<>();

        while (!start.isAfter(end)) {
            String formattedMonth = start.format(formatter); // e.g., "March 2024"
            String lowerCaseMonth = formattedMonth.toLowerCase();

            Rent rent = rentMap.get(lowerCaseMonth);
            if (rent != null) {
                finalRentList.add(rent);
            } else {
                // Create and save new unpaid Rent
                Rent unpaidRent = new Rent();
                unpaidRent.setTenant(tenant);
                unpaidRent.setIsPaid(false);
                unpaidRent.setNotes(formattedMonth + " rent");
                unpaidRent.setAmount(tenant.getRoomRentAmount());
                unpaidRent.setRentAmount(tenant.getRoomRentAmount());

                // Optional: Set due date as 5th of that month
                LocalDate dueDate = start.atDay(5);
                unpaidRent.setDueDate(dueDate.toString());

                rentRepository.save(unpaidRent); // Save missing rent
                finalRentList.add(unpaidRent);
            }

            start = start.plusMonths(1);
        }

        return finalRentList;
    }
}

