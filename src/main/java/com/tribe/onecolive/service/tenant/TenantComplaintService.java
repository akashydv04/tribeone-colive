package com.tribe.onecolive.service.tenant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    public TenantRaiseComplaintDetails saveTenantComplaint(TenantRaiseComplaintFrontRequest request) {
        // Get the currently authenticated user
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        TenantDetails result = Utils.getTenantDetails(tenantDetailsRepository,user.getEmail(), user.getMobileNumber());

        // You can validate the tenant details before saving
        // validateTenantDetails(addTenantRequest);

        TenantRaiseComplaintDetails complaintRequest = new TenantRaiseComplaintDetails();
        complaintRequest.setComplaintDescription(request.getComplaintDescription());
        complaintRequest.setComplaintTitle(request.getComplaintTitle());
        complaintRequest.setPropertyOwnerId(request.getPropertyOwnerId());
        complaintRequest.setTenantId(result.getId());
        return tenantComplaintRepository.save(complaintRequest);
    }
    
}
