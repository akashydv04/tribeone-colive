package com.tribe.onecolive.service.rent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.exception.ResourceNotFoundException;
import com.tribe.onecolive.model.rent.Rent;
import com.tribe.onecolive.model.rent.RentRequestDTO;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.rent.RentRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;

import java.util.List;

@Service
public class RentService {
    @Autowired
    private RentRepository rentRepository;

    @Autowired
    private TenantRepository tenantRepository;

    public Rent addRent(RentRequestDTO request) {
        TenantDetails tenant = tenantRepository.findById(request.getTenantId())
            .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + request.getTenantId()));

        // Create Rent object
        Rent rent = new Rent();
        rent.setTenant(tenant);
        rent.setAmount(request.getAmount());
        rent.setDueDate(request.getDueDate());
        rent.setPaymentDate(request.getPaymentDate());
        rent.setIsPaid(request.getIsPaid());
        rent.setNotes(request.getNotes());
        rent.setPaymentId(request.getPaymentId());
        rent.setOrderId(request.getOrderId());

        // Save Rent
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

