package com.tribe.onecolive.controller.property_owner;

import com.tribe.onecolive.model.property_owner.PropertyOwnerTransactionDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PropertyOwnerTransactionRepository
    extends JpaRepository<PropertyOwnerTransactionDetails, Long> {}
