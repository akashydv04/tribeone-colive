package com.keshavnest.keshavnest.service.tenant;

import com.keshavnest.keshavnest.exception.MaxLimitException;
import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.model.tenant.request.TenantRaiseComplaintFrontRequest;
import com.keshavnest.keshavnest.model.tenant.response.TenantDetails;
import com.keshavnest.keshavnest.model.tenant.response.TenantRaiseComplaintDetails;
import com.keshavnest.keshavnest.repository.UserRepository;
import com.keshavnest.keshavnest.repository.tenant.TenantComplaintRepository;
import com.keshavnest.keshavnest.repository.tenant.TenantRepository;
import com.keshavnest.keshavnest.util.Utils;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TenantComplaintService {

  @Autowired private TenantComplaintRepository tenantComplaintRepository;
  ;

  @Autowired private UserRepository userRepository;
  @Autowired private TenantRepository tenantDetailsRepository;

  /** Complaint status 1. Resolved 2. Pending 3. Rejected */
  public TenantRaiseComplaintDetails saveTenantComplaint(TenantRaiseComplaintFrontRequest request) {
    // Get the currently authenticated user
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    TenantDetails result =
        Utils.getTenantDetails(tenantDetailsRepository, user.getEmail(), user.getMobileNumber());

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
    TenantDetails result =
        Utils.getTenantDetails(tenantDetailsRepository, user.getEmail(), user.getMobileNumber());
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
    if (count >= 3) {
      throw new MaxLimitException(
          "You have reached the maximum limit of active complaints for this property.");
    }
  }

  public TenantRaiseComplaintDetails updateComplaint(TenantRaiseComplaintDetails request) {
    return tenantComplaintRepository.save(request);
  }
}
