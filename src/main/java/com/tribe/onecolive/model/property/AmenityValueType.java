package com.tribe.onecolive.model.property;

import com.fasterxml.jackson.annotation.JsonValue;

public enum AmenityValueType {
  BOOLEAN("boolean"),
  NUMBER("number"),
  STRING("string");

  private final String jsonValue;

  AmenityValueType(String jsonValue) {
    this.jsonValue = jsonValue;
  }

  @JsonValue
  public String getJsonValue() {
    return jsonValue;
  }

  public boolean accepts(Object value) {
    return switch (this) {
      case BOOLEAN -> value instanceof Boolean;
      case NUMBER -> value instanceof Number;
      case STRING -> value instanceof String;
    };
  }
}
