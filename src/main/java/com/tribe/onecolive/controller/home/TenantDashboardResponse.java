package com.tribe.onecolive.controller.home;

public class TenantDashboardResponse {
    private Boolean rentPaid;
    private Double pendingRentAmount;
    private String paymentDueDate;
    private long pendingComplaintCount;
    private long pendingRequestCount;

    // Getters and setters
    
    public Boolean getRentPaid() {
        return rentPaid;
    }
    public void setRentPaid(Boolean rentPaid) {
        this.rentPaid = rentPaid;
    }
    public Double getPendingRentAmount() {
        return pendingRentAmount;
    }
    public void setPendingRentAmount(Double pendingRentAmount) {
        this.pendingRentAmount = pendingRentAmount;
    }
    public String getPaymentDueDate() {
        return paymentDueDate;
    }
    public void setPaymentDueDate(String paymentDueDate) {
        this.paymentDueDate = paymentDueDate;
    }
    public long getPendingComplaintCount() {
        return pendingComplaintCount;
    }
    public void setPendingComplaintCount(long pendingComplaintCount) {
        this.pendingComplaintCount = pendingComplaintCount;
    }
    public long getPendingRequestCount() {
        return pendingRequestCount;
    }
    public void setPendingRequestCount(long pendingRequestCount) {
        this.pendingRequestCount = pendingRequestCount;
    }

}
