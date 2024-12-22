package com.tribe.onecolive.repository.rent;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tribe.onecolive.model.rent.Rent;

import java.util.List;

public interface RentRepository extends JpaRepository<Rent, Long> {
    List<Rent> findByTenantId(Long tenantId);
}

