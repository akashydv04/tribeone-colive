package com.keshavnest.keshavnest.controller.property;

import com.keshavnest.keshavnest.model.property.PropertyDetailsDTO;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PropertyRepository extends JpaRepository<PropertyDetailsDTO, Long> {

  List<PropertyDetailsDTO> findByPropertyOwner(String propertyOwner);
}
