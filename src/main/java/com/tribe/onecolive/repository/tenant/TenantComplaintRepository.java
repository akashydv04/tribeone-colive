package com.tribe.onecolive.repository.tenant;

import com.tribe.onecolive.model.tenant.response.TenantRaiseComplaintDetails;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantComplaintRepository extends JpaRepository<TenantRaiseComplaintDetails, Long>{
    
}
