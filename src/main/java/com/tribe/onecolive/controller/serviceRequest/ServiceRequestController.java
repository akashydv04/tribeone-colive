package com.tribe.onecolive.controller.serviceRequest;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/serviceRequest")
public class ServiceRequestController {

    @Autowired
    private ServiceRequestService serviceRequestService;
    
    @PostMapping
    public ResponseEntity<ServiceRequest> raiseServiceRequest(@RequestBody ServiceRequestDTO serviceRequestDTO) {
        try {
            ServiceRequest serviceRequest = serviceRequestService.raiseServiceRequest(
                serviceRequestDTO.getTenantId(),
                serviceRequestDTO.getRequestType(),
                serviceRequestDTO.getDescription()
            );
            return new ResponseEntity<>(serviceRequest, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{tenantId}")
    public ResponseEntity<List<ServiceRequest>> getRentByTenant(@PathVariable Long tenantId) {
        List<ServiceRequest> list = serviceRequestService.getServiceRequestsByTenantId(tenantId);
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    // get service requests by tenant
    @GetMapping("/getServiceRequestsByTenant")
    public ResponseEntity<List<ServiceRequest>> getServiceRequestsByTenant() {
        List<ServiceRequest> list = serviceRequestService.getServiceRequestsForTenant();
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    // get service requests by owner
    @GetMapping("/getServiceRequestsByOwner")
    public ResponseEntity<List<ServiceRequest>> getServiceRequestsByOwner() {
        List<ServiceRequest> list = serviceRequestService.getServiceRequestsForOwner();
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    //update service request
    @PostMapping("/updateServiceRequest")
    public ResponseEntity<ServiceRequest> updateServiceRequest(@RequestBody UpdateServiceRequest request) {
        try {
            ServiceRequest serviceRequest = serviceRequestService.updaServiceRequest(request);
            return new ResponseEntity<>(serviceRequest, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
