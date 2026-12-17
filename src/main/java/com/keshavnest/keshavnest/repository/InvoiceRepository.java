package com.keshavnest.keshavnest.repository;

import com.keshavnest.keshavnest.model.invoice.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

  Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

  List<Invoice> findByTenantId(Long tenantId);

  List<Invoice> findByRentId(Long rentId);

  List<Invoice> findByStatus(String status);

  @Query("SELECT i FROM Invoice i WHERE i.tenant.id = :tenantId AND i.status = :status")
  List<Invoice> findByTenantIdAndStatus(@Param("tenantId") Long tenantId, @Param("status") String status);

  @Query("SELECT i FROM Invoice i WHERE i.invoiceDate BETWEEN :startDate AND :endDate")
  List<Invoice> findByInvoiceDateBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

  @Query("SELECT i FROM Invoice i WHERE i.tenant.id = :tenantId ORDER BY i.invoiceDate DESC")
  List<Invoice> findByTenantIdOrderByInvoiceDateDesc(@Param("tenantId") Long tenantId);

  @Query("SELECT i FROM Invoice i WHERE i.dueDate < :currentDate AND i.status != 'PAID'")
  List<Invoice> findOverdueInvoices(@Param("currentDate") LocalDateTime currentDate);

  @Query("SELECT COUNT(i) FROM Invoice i WHERE i.tenant.id = :tenantId")
  Long countByTenantId(@Param("tenantId") Long tenantId);

  // TODO: Implement property owner query when property relationship is established
  // @Query("SELECT i FROM Invoice i WHERE i.rent.property.propertyOwnerEmail = :ownerEmail ORDER BY i.invoiceDate DESC")
  // List<Invoice> findByPropertyOwnerEmailOrderByInvoiceDateDesc(@Param("ownerEmail") String ownerEmail);
}