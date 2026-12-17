package com.keshavnest.keshavnest.repository.tenant;

import com.keshavnest.keshavnest.model.tenant.response.TenantDetails;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface TenantRepository extends JpaRepository<TenantDetails, Long> {
  List<TenantDetails> findByUserId(Long long1);

  Optional<TenantDetails> findByEmail(String email);

  Optional<TenantDetails> findByMobileNumber(String mobile_number);

  @Modifying
  @Query(
      "UPDATE TenantDetails t SET t.roomRentAmount = :roomRentAmount, t.totalPendingAmount = :totalPendingAmount, t.isRentPaid = :isRentPaid WHERE t.id = :tenantId")
  void updateRentDetails(
      Long tenantId, double roomRentAmount, double totalPendingAmount, Boolean isRentPaid);
}
