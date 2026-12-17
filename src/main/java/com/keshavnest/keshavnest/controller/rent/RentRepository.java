package com.keshavnest.keshavnest.controller.rent;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentRepository extends JpaRepository<Rent, Long> {
  List<Rent> findByTenantId(Long tenantId);
}
