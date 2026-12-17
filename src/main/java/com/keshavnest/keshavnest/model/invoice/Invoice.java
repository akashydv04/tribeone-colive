package com.keshavnest.keshavnest.model.invoice;

import com.keshavnest.keshavnest.model.tenant.response.TenantDetails;
import com.keshavnest.keshavnest.controller.rent.Rent;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "invoices",
    indexes = {
      @Index(name = "idx_invoice_tenant_id", columnList = "tenant_id"),
      @Index(name = "idx_invoice_rent_id", columnList = "rent_id"),
      @Index(name = "idx_invoice_number", columnList = "invoiceNumber"),
      @Index(name = "idx_invoice_status", columnList = "status"),
      @Index(name = "idx_invoice_created_date", columnList = "createdDate")
    })
@Data
public class Invoice {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "invoice_number", unique = true, nullable = false)
  private String invoiceNumber;

  @ManyToOne
  @JoinColumn(name = "tenant_id", nullable = false)
  private TenantDetails tenant;

  @ManyToOne
  @JoinColumn(name = "rent_id", nullable = false)
  private Rent rent;

  @Column(name = "amount", nullable = false)
  private Double amount;

  @Column(name = "tax_amount")
  private Double taxAmount;

  @Column(name = "total_amount", nullable = false)
  private Double totalAmount;

  @Column(name = "invoice_date", nullable = false)
  private LocalDateTime invoiceDate;

  @Column(name = "due_date")
  private LocalDateTime dueDate;

  @Column(name = "payment_date")
  private LocalDateTime paymentDate;

  @Column(name = "status", nullable = false)
  private String status; // GENERATED, SENT, PAID, OVERDUE

  @Column(name = "pdf_file_path")
  private String pdfFilePath;

  @Column(name = "pdf_url")
  private String pdfUrl;

  @Column(name = "created_date", nullable = false)
  private LocalDateTime createdDate;

  @Column(name = "updated_date")
  private LocalDateTime updatedDate;

  @Column(name = "notes")
  private String notes;

  @Column(name = "property_name")
  private String propertyName;

  @Column(name = "room_number")
  private String roomNumber;

  @PrePersist
  protected void onCreate() {
    createdDate = LocalDateTime.now();
    if (invoiceDate == null) {
      invoiceDate = LocalDateTime.now();
    }
    if (status == null) {
      status = "GENERATED";
    }
  }

  @PreUpdate
  protected void onUpdate() {
    updatedDate = LocalDateTime.now();
  }

  // Getters and Setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getInvoiceNumber() { return invoiceNumber; }
  public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

  public TenantDetails getTenant() { return tenant; }
  public void setTenant(TenantDetails tenant) { this.tenant = tenant; }

  public Rent getRent() { return rent; }
  public void setRent(Rent rent) { this.rent = rent; }

  public Double getAmount() { return amount; }
  public void setAmount(Double amount) { this.amount = amount; }

  public Double getTaxAmount() { return taxAmount; }
  public void setTaxAmount(Double taxAmount) { this.taxAmount = taxAmount; }

  public Double getTotalAmount() { return totalAmount; }
  public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

  public LocalDateTime getInvoiceDate() { return invoiceDate; }
  public void setInvoiceDate(LocalDateTime invoiceDate) { this.invoiceDate = invoiceDate; }

  public LocalDateTime getDueDate() { return dueDate; }
  public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

  public LocalDateTime getPaymentDate() { return paymentDate; }
  public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }

  public String getPdfFilePath() { return pdfFilePath; }
  public void setPdfFilePath(String pdfFilePath) { this.pdfFilePath = pdfFilePath; }

  public String getPdfUrl() { return pdfUrl; }
  public void setPdfUrl(String pdfUrl) { this.pdfUrl = pdfUrl; }

  public LocalDateTime getCreatedDate() { return createdDate; }
  public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

  public LocalDateTime getUpdatedDate() { return updatedDate; }
  public void setUpdatedDate(LocalDateTime updatedDate) { this.updatedDate = updatedDate; }

  public String getNotes() { return notes; }
  public void setNotes(String notes) { this.notes = notes; }

  public String getPropertyName() { return propertyName; }
  public void setPropertyName(String propertyName) { this.propertyName = propertyName; }

  public String getRoomNumber() { return roomNumber; }
  public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
}