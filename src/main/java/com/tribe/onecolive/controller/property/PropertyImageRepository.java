package com.tribe.onecolive.controller.property;

import com.tribe.onecolive.model.property.PropertyImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {

  List<PropertyImage> findByPropertyId(Long propertyId);

  List<PropertyImage> findByUserIdAndPropertyIsNull(Long userId);
}