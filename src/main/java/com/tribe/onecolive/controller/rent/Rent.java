package com.tribe.onecolive.controller.rent;

import jakarta.persistence.*;
import com.tribe.onecolive.model.tenant.response.TenantDetails;

@Entity
@Table(indexes = {
    @Index(name = "idx_rent_tenant_id", columnList = "tenant_id"),
    @Index(name = "idx_rent_is_paid", columnList = "isPaid"),
    @Index(name = "idx_rent_due_date", columnList = "dueDate"),
    @Index(name = "idx_rent_payment_id", columnList = "paymentId")
})
public class Rent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantDetails tenant;

    private Double amount;
    private Double rentAmount;
    private String dueDate;
    private String paymentDate;
    private Boolean isPaid;
    private String notes;

    private String paymentId;
    private String orderId;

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

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public Boolean getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getPaymentId() {
        return paymentId;
    }
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }
    public String getOrderId() {
        return orderId;
    }
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    public Double getRentAmount() {
        return rentAmount;
    }
    public void setRentAmount(Double rentAmount) {
        this.rentAmount = rentAmount;
    }
}

