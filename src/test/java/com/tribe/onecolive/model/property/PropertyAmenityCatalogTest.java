package com.tribe.onecolive.model.property;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class PropertyAmenityCatalogTest {

  @Test
  void catalogContainsAllSupportedBooleanAmenities() {
    assertEquals(35, PropertyAmenityCatalog.getOptions().size());
    assertTrue(
        PropertyAmenityCatalog.getOptions().stream()
            .allMatch(option -> option.valueType() == AmenityValueType.BOOLEAN));
  }

  @Test
  void validatesOptionalAmenitiesAndRejectsUnknownOrIncorrectValues() {
    PropertyAmenityCatalog.validate(null);
    PropertyAmenityCatalog.validate(Map.of("HIGH_SPEED_WIFI_BROADBAND", true));

    assertThrows(
        IllegalArgumentException.class,
        () -> PropertyAmenityCatalog.validate(Map.of("HIGH_SPEED_WIFI_BROADBAND", "available")));
    assertThrows(
        IllegalArgumentException.class,
        () -> PropertyAmenityCatalog.validate(Map.of("UNKNOWN_AMENITY", true)));
  }
}
