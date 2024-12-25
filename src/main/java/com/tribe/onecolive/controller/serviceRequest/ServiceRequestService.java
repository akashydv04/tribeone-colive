package com.tribe.onecolive.controller.serviceRequest;

import static org.mockito.Mockito.description;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.exception.MaxLimitException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

@Service
public class ServiceRequestService {
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    @Autowired
    private TenantRepository tenantRepository;
    @Autowired
    private UserRepository userRepository;

    // Method to raise a service request
    public ServiceRequest raiseServiceRequest(Long tenantId, String requestType, String description) {
        TenantDetails tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        ServiceRequest serviceRequest = new ServiceRequest();
        serviceRequest.setTenant(tenant);
        serviceRequest.setRequestType(requestType);
        serviceRequest.setDescription(description);
        serviceRequest.setStatus("Pending");
        serviceRequest.setCreatedDate(new Date());
        serviceRequest.setUpdatedDate(new Date());
        serviceRequest.setPropertyOwnerId(tenant.getUserId());

        if(isServiceRequestPending(serviceRequest)){
            throw new MaxLimitException("Service request already pending for the tenant");
        }

        return serviceRequestRepository.save(serviceRequest);
    }

    private boolean isServiceRequestPending(ServiceRequest serviceRequest) {
        List<ServiceRequest> serviceRequests = serviceRequestRepository.findAllByTenantId(serviceRequest.getTenant().getId());
        for(ServiceRequest request : serviceRequests){
            if(request.getRequestType().equalsIgnoreCase(serviceRequest.getRequestType()) && request.getStatus().equalsIgnoreCase("Pending")){
                return true;
            }
        }
        return false;
    }

    //Method for get service request for tenant
    public List<ServiceRequest> getServiceRequestsForTenant() {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        TenantDetails result = Utils.getTenantDetails(tenantRepository,user.getEmail(), user.getMobileNumber());
        return serviceRequestRepository.findAllByTenantId(result.getId());
    }

    public List<ServiceRequest> getServiceRequestsByTenantId(Long tenantId) {
        return serviceRequestRepository.findAllByTenantId(tenantId);
    }

    //Method for get service request for owner
    public List<ServiceRequest> getServiceRequestsForOwner() {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        return serviceRequestRepository.findAllByPropertyOwnerId(user.getId());
    }

    //Method for update service request status
    public ServiceRequest updaServiceRequest(UpdateServiceRequest request) {
        ServiceRequest result = serviceRequestRepository.getReferenceById(request.getId());
        result.setStatus(request.getStatus());
        result.setDescription(request.getDescription());
        result.setRequestType(request.getRequestType());
        result.setUpdatedDate(new Date());
        result.setCreatedDate(result.getCreatedDate());
        return serviceRequestRepository.save(result);
    }
}
