package com.tribe.onecolive.model.property_owner;

public class PropertyOwnerTransactionRequest {

    private double amount;
    
    private String paymentId;
    
    private String transactionStatus;
    
    private String transactionDate;
    
    private Long propertyOwnerId;
    
    private Long tenantId;
    
    private Long propertyId;

    public PropertyOwnerTransactionRequest() {
    }

    public PropertyOwnerTransactionRequest(double amount, String paymentId, String transactionStatus, String transactionDate, Long propertyOwnerId, Long tenantId, Long propertyId) {
        this.amount = amount;
        this.paymentId = paymentId;
        this.transactionStatus = transactionStatus;
        this.transactionDate = transactionDate;
        this.propertyOwnerId = propertyOwnerId;
        this.tenantId = tenantId;
        this.propertyId = propertyId;
    }

    // Getters and setters

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public Long getPropertyOwnerId() {
        return propertyOwnerId;
    }

    public void setPropertyOwnerId(Long propertyOwnerId) {
        this.propertyOwnerId = propertyOwnerId;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public Long getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(Long propertyId) {
        this.propertyId = propertyId;
    }
}
