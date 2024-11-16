package com.tribe.onecolive.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tribe.onecolive.model.TenantDetails;

public interface TenantRepository extends JpaRepository<TenantDetails, Long> {
    List<TenantDetails> findByUserId(Long long1);
}
