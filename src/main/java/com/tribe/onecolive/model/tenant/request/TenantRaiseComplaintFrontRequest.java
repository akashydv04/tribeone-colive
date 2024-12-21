package com.tribe.onecolive.model.tenant.request;

public class TenantRaiseComplaintFrontRequest {
    private Long propertyOwnerId;
    private String complaintDescription;
    private String complaintTitle;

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
    public String getComplaintTitle() {
        return complaintTitle;
    }
    public void setComplaintTitle(String complaintTitle) {
        this.complaintTitle = complaintTitle;
    }
    
}
