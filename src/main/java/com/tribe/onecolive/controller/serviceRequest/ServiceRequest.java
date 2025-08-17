package com.tribe.onecolive.controller.serviceRequest;

import jakarta.persistence.*;

import com.tribe.onecolive.model.tenant.response.TenantDetails;

@Entity
@Table(indexes = {
    @Index(name = "idx_service_request_tenant_id", columnList = "tenant_id"),
    @Index(name = "idx_service_request_status", columnList = "status"),
    @Index(name = "idx_service_request_property_owner_id", columnList = "propertyOwnerId"),
    @Index(name = "idx_service_request_created_date", columnList = "createdDate")
})
public class ServiceRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantDetails tenant;

    private String requestType; // E.g., "Plumbing", "Electrical", etc.
    private String description; // Description of the issue
    private String status; // Status of the service request (e.g., "Pending", "Completed")
    private String createdDate;
    private String updatedDate;
    private Long propertyOwnerId;

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TenantDetails getTenant() {
        return tenant;
    }

    public void setTenant(TenantDetails tenant) {
        this.tenant = tenant;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public String getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(String updatedDate) {
        this.updatedDate = updatedDate;
    }

    public Long getPropertyOwnerId() {
        return propertyOwnerId;
    }

    public void setPropertyOwnerId(Long propertyOwnerId) {
        this.propertyOwnerId = propertyOwnerId;
    }
}

