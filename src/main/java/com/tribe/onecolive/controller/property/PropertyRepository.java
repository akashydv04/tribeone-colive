package com.tribe.onecolive.controller.property;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tribe.onecolive.model.property.PropertyDetailsDTO;


@Repository
public interface PropertyRepository extends JpaRepository<PropertyDetailsDTO, Long> {

    List<PropertyDetailsDTO> findByPropertyOwner(String propertyOwner);


}
