package com.tribe.onecolive.model.property;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.LinkedHashMap;
import java.util.Map;

@Converter
public class PropertyAmenitiesConverter implements AttributeConverter<Map<String, Object>, String> {

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
  private static final TypeReference<LinkedHashMap<String, Object>> MAP_TYPE =
      new TypeReference<>() {};

  @Override
  public String convertToDatabaseColumn(Map<String, Object> amenities) {
    if (amenities == null) {
      return null;
    }
    try {
      return OBJECT_MAPPER.writeValueAsString(amenities);
    } catch (Exception e) {
      throw new IllegalArgumentException("Unable to serialize property amenities", e);
    }
  }

  @Override
  public Map<String, Object> convertToEntityAttribute(String storedAmenities) {
    if (storedAmenities == null || storedAmenities.isBlank()) {
      return new LinkedHashMap<>();
    }
    try {
      return OBJECT_MAPPER.readValue(storedAmenities, MAP_TYPE);
    } catch (Exception e) {
      throw new IllegalStateException("Unable to deserialize stored property amenities", e);
    }
  }
}
