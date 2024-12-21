package com.tribe.onecolive.model.tenant.response;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tenant_complaints")
public class TenantRaiseComplaintDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long propertyOwnerId;
    private String complaintDescription;
    private Long tenantId;
    private String complaintTitle;
    private String complaintStatus;

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public Long getPropertyOwnerId() {
        return propertyOwnerId;
    }
    public void setPropertyOwnerId(Long propertyOwnerId) {
        this.propertyOwnerId = propertyOwnerId;
    }

    public String getComplaintDescription() {
        return complaintDescription;
    }
    public void setComplaintDescription(String complaintDescription) {
        this.complaintDescription = complaintDescription;
    }
    public Long getTenantId() {
        return tenantId;
    }
    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }
    public String getComplaintTitle() {
        return complaintTitle;
    }
    public void setComplaintTitle(String complaintTitle) {
        this.complaintTitle = complaintTitle;
    }

    public String getComplaintStatus() {
        return complaintStatus;
    }
    public void setComplaintStatus(String complaintStatus) {
        this.complaintStatus = complaintStatus;
    }
    
}
