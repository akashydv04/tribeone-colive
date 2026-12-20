package com.tribe.onecolive.controller.tenant;

import com.tribe.onecolive.model.tenant.request.TenantRaiseComplaintFrontRequest;
import com.tribe.onecolive.model.tenant.response.TenantRaiseComplaintDetails;
import com.tribe.onecolive.service.tenant.TenantComplaintService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant")
public class TenantComplaintController {

  @Autowired private TenantComplaintService tenantService;

  @PostMapping("/raiseComplaint")
  public ResponseEntity<TenantRaiseComplaintDetails> raiseComplaint(
      @RequestBody TenantRaiseComplaintFrontRequest tenantRequest) {
    TenantRaiseComplaintDetails saveComplaint = tenantService.saveTenantComplaint(tenantRequest);
    return new ResponseEntity<>(saveComplaint, HttpStatus.CREATED);
  }

  @GetMapping("/{tenantId}")
  public ResponseEntity<List<TenantRaiseComplaintDetails>> getRentByTenant(
      @PathVariable Long tenantId) {
    List<TenantRaiseComplaintDetails> list = tenantService.getComplaintListByTenantId(tenantId);
    return new ResponseEntity<>(list, HttpStatus.OK);
  }

  @GetMapping("/getComplaintListByTenant")
  public ResponseEntity<List<TenantRaiseComplaintDetails>> getAllTenantComplaints() {
    List<TenantRaiseComplaintDetails> tenants = tenantService.getComplaintListByTenant();
    return new ResponseEntity<>(tenants, HttpStatus.OK);
  }

  @GetMapping("/getComplaintListByOwner/{propertyOwnerId}")
  public ResponseEntity<List<TenantRaiseComplaintDetails>> getComplaintListByOwner(
      @PathVariable Long propertyOwnerId) {
    List<TenantRaiseComplaintDetails> tenants = tenantService.getComplaintListByOwner(propertyOwnerId);
    return new ResponseEntity<>(tenants, HttpStatus.OK);
  }

  @PostMapping("/updateComplaint")
  public ResponseEntity<TenantRaiseComplaintDetails> updatedComplaint(
      @RequestBody TenantRaiseComplaintDetails request) {
    TenantRaiseComplaintDetails updatedComplaint = tenantService.updateComplaint(request);
    return new ResponseEntity<>(updatedComplaint, HttpStatus.OK);
  }
}
