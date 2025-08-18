package com.tribe.onecolive.model.property_owner;

/*************  ✨ Codeium Command 🌟  *************/
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "property_owner_transactions", indexes = {
    @Index(name = "idx_transaction_property_owner_id", columnList = "propertyOwnerId"),
    @Index(name = "idx_transaction_tenant_id", columnList = "tenantId"),
    @Index(name = "idx_transaction_status", columnList = "transactionStatus"),
    @Index(name = "idx_transaction_date", columnList = "transactionDate"),
    @Index(name = "idx_transaction_payment_id", columnList = "paymentId")
})
@Data
public class PropertyOwnerTransactionDetails {    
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

    public PropertyOwnerTransactionDetails() {
    }

    public PropertyOwnerTransactionDetails(double amount, String paymentId, String transactionStatus, String transactionDate, Long propertyOwnerId, Long tenantId, Long propertyId) {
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
