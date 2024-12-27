package com.tribe.onecolive.repository.tenant;

import com.tribe.onecolive.model.tenant.response.TenantRaiseComplaintDetails;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantComplaintRepository extends JpaRepository<TenantRaiseComplaintDetails, Long>{
    List<TenantRaiseComplaintDetails> findByTenantId(Long tenantId);
    List<TenantRaiseComplaintDetails> findByPropertyOwnerId(Long propertyOwnerId);
    long countByTenantIdAndComplaintStatus(Long tenantId, String complaintStatus);
}
