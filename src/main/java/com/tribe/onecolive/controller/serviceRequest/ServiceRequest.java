package com.tribe.onecolive.controller.serviceRequest;

import jakarta.persistence.*;
import java.util.Date;

import com.tribe.onecolive.model.tenant.response.TenantDetails;

@Entity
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
    private Date createdDate;
    private Date updatedDate;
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

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public Date getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

    public Long getPropertyOwnerId() {
        return propertyOwnerId;
    }

    public void setPropertyOwnerId(Long propertyOwnerId) {
        this.propertyOwnerId = propertyOwnerId;
    }
}

