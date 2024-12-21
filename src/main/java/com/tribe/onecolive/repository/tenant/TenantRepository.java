package com.tribe.onecolive.repository.tenant;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tribe.onecolive.model.tenant.response.TenantDetails;

import java.util.Optional;

public interface TenantRepository extends JpaRepository<TenantDetails, Long> {
    List<TenantDetails> findByUserId(Long long1);
    Optional<TenantDetails> findByEmail(String email);
    Optional<TenantDetails> findByMobileNumber(String mobile_number);
}
