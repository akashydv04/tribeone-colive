package com.tribe.onecolive.controller.rent;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentRepository extends JpaRepository<Rent, Long> {
    List<Rent> findByTenantId(Long tenantId);
}

