package com.tribe.onecolive.service.tenant;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.exception.MaxLimitException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.request.TenantRaiseComplaintFrontRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantRaiseComplaintDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantComplaintRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

@Service
public class TenantComplaintService {

    @Autowired
    private TenantComplaintRepository tenantComplaintRepository;;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TenantRepository tenantDetailsRepository;

    /**
     * 
     * Complaint status
     * 1. Resolved
     * 2. Pending
     * 3. Rejected
     */

    public TenantRaiseComplaintDetails saveTenantComplaint(TenantRaiseComplaintFrontRequest request) {
        // Get the currently authenticated user
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        TenantDetails result = Utils.getTenantDetails(tenantDetailsRepository,user.getEmail(), user.getMobileNumber());

        // You can validate the tenant details before saving
        validateComplaints(result.getId());
        
        TenantRaiseComplaintDetails complaintRequest = new TenantRaiseComplaintDetails();
        complaintRequest.setComplaintDescription(request.getComplaintDescription());
        complaintRequest.setComplaintTitle(request.getComplaintTitle());
        complaintRequest.setPropertyOwnerId(request.getPropertyOwnerId());
        complaintRequest.setTenantId(result.getId());
        complaintRequest.setComplaintStatus("Pending");
        return tenantComplaintRepository.save(complaintRequest);
    }

    public List<TenantRaiseComplaintDetails> getAllTenantComplaints() {
        return tenantComplaintRepository.findAll();
    }

    public List<TenantRaiseComplaintDetails> getComplaintListByTenantId(Long tenantId) {
        return tenantComplaintRepository.findByTenantId(tenantId);
    }
    
    public List<TenantRaiseComplaintDetails> getComplaintListByTenant() {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        TenantDetails result = Utils.getTenantDetails(tenantDetailsRepository,user.getEmail(), user.getMobileNumber());
        return tenantComplaintRepository.findByTenantId(result.getId());
    }

    public List<TenantRaiseComplaintDetails> getComplaintListByOwner() {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        return tenantComplaintRepository.findByPropertyOwnerId(user.getId());
    }
        
    private void validateComplaints(Long id) {

        List<TenantRaiseComplaintDetails> list = new ArrayList<>();
        list = tenantComplaintRepository.findByPropertyOwnerId(12L);
        int count = list.size();
        if(count >= 3){
            throw new MaxLimitException("You have reached the maximum limit of active complaints for this property.");
        }
    }

    public TenantRaiseComplaintDetails updateComplaint(TenantRaiseComplaintDetails request) {
        return tenantComplaintRepository.save(request);
    }
    
}
