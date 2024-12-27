package com.tribe.onecolive.controller.serviceRequest;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long>{

    List<ServiceRequest> findAllByTenantId(Long tenant_id);
    List<ServiceRequest> findAllByPropertyOwnerId(Long propertyOwnerId);
    long countByTenantIdAndStatus(Long tenantId, String status);
    
}
