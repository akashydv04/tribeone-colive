package com.keshavnest.keshavnest.model.room;

public enum RoomType {
  SINGLE("Single Sharing", 1),
  DOUBLE("Double Sharing", 2);

  private final String displayName;
  private final int maxCapacity;

  RoomType(String displayName, int maxCapacity) {
    this.displayName = displayName;
    this.maxCapacity = maxCapacity;
  }

  public String getDisplayName() {
    return displayName;
  }

  public int getMaxCapacity() {
    return maxCapacity;
  }

  @Override
  public String toString() {
    return displayName;
  }
}
