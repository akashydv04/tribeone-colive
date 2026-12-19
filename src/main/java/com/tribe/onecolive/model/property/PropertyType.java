package com.tribe.onecolive.model.property;

public enum PropertyType {
  ONE_RK("1RK"),
  ONE_BHK("1 BHK"),
  TWO_BHK("2 BHK"),
  THREE_BHK("3 BHK"),
  FOUR_BHK("4 BHK");

  private final String displayName;

  PropertyType(String displayName) {
    this.displayName = displayName;
  }

  public String getDisplayName() {
    return displayName;
  }
}