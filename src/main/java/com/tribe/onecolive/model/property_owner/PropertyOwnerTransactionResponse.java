package com.tribe.onecolive.model.property_owner;

/*************  ✨ Codeium Command 🌟  *************/
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "property_owner_transactions")
@Data
public class PropertyOwnerTransactionResponse {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private double amount;
    
    private String paymentId;
    
    private String transactionStatus;
    
    private String transactionDate;
    
    private Long propertyOwnerId;
    
    private Long tenantId;
    
    private Long propertyId;

    public PropertyOwnerTransactionResponse() {
    }

    public PropertyOwnerTransactionResponse(double amount, String paymentId, String transactionStatus, String transactionDate, Long propertyOwnerId, Long tenantId, Long propertyId) {
        this.amount = amount;
        this.paymentId = paymentId;
        this.transactionStatus = transactionStatus;
        this.transactionDate = transactionDate;
        this.propertyOwnerId = propertyOwnerId;
        this.tenantId = tenantId;
        this.propertyId = propertyId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
}
