package com.tribe.onecolive.service.tenant;

import com.tribe.onecolive.exception.MaxLimitException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.request.TenantRaiseComplaintFrontRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantRaiseComplaintDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantComplaintRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantComplaintService {

  @Autowired private TenantComplaintRepository tenantComplaintRepository;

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

  public List<TenantRaiseComplaintDetails> getComplaintListByOwner(Long propertyOwnerId) {
    return tenantComplaintRepository.findByPropertyOwnerId(propertyOwnerId);
  }

  public Optional<String> getComplaintStatus(Long complaintId) {
    return tenantComplaintRepository
        .findById(complaintId)
        .map(TenantRaiseComplaintDetails::getComplaintStatus);
  }

  public Optional<TenantRaiseComplaintDetails> getComplaintDetails(Long complaintId) {
    return tenantComplaintRepository.findById(complaintId);
  }

  @Transactional
  public String reopenComplaint(Long complaintId, Long userId, String reopenReason) {
    TenantRaiseComplaintDetails complaint =
        tenantComplaintRepository
            .findById(complaintId)
            .orElseThrow(() -> new RuntimeException("Complaint not found"));

    String previousStatus = complaint.getComplaintStatus();
    if (!"Resolved".equals(previousStatus) && !"Closed".equals(previousStatus)) {
      throw new IllegalStateException(
          "Complaint cannot be reopened from status: " + previousStatus);
    }

    complaint.setComplaintStatus("Reopened");
    tenantComplaintRepository.save(complaint);
    return previousStatus;
  }

  private void validateComplaints(Long tenantId) {
    List<TenantRaiseComplaintDetails> list = tenantComplaintRepository.findByTenantId(tenantId);
    long activeCount =
        list.stream()
            .filter(
                c -> {
                  String status = c.getComplaintStatus();
                  return status == null
                      || "Pending".equalsIgnoreCase(status)
                      || "Reopened".equalsIgnoreCase(status);
                })
            .count();
    if (activeCount >= 3) {
      throw new MaxLimitException(
          "You have reached the maximum limit of active complaints for this property.");
    }
  }

  public TenantRaiseComplaintDetails updateComplaint(TenantRaiseComplaintDetails request) {
    return tenantComplaintRepository.save(request);
  }
}
