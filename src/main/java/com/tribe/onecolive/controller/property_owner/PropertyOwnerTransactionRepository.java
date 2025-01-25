package com.tribe.onecolive.controller.property_owner;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tribe.onecolive.model.property_owner.PropertyOwnerTransactionResponse;

@Repository
public interface PropertyOwnerTransactionRepository extends JpaRepository<PropertyOwnerTransactionResponse, Long> {
}
