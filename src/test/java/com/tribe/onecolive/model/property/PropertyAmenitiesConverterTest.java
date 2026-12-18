package com.tribe.onecolive.model.property;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PropertyAmenitiesConverterTest {

  private final PropertyAmenitiesConverter converter = new PropertyAmenitiesConverter();

  @Test
  void preservesScalarValueTypesAcrossPersistenceConversion() {
    Map<String, Object> amenities = new LinkedHashMap<>();
    amenities.put("boolean", true);
    amenities.put("number", 3);
    amenities.put("string", "shared");

    Map<String, Object> restored =
        converter.convertToEntityAttribute(converter.convertToDatabaseColumn(amenities));

    assertEquals(Boolean.TRUE, restored.get("boolean"));
    assertEquals(3, restored.get("number"));
    assertEquals("shared", restored.get("string"));
  }
}
