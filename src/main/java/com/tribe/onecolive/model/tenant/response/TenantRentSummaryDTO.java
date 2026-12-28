package com.tribe.onecolive.model.tenant.response;

public class TenantRentSummaryDTO {
  private Double roomRentAmount;
  private Double totalPendingAmount;
  private Boolean isRentPaid;
  private String rentStatus;
  private Integer daysOverdue;
  private String dueDate;

  public TenantRentSummaryDTO() {}

  public TenantRentSummaryDTO(
      Double roomRentAmount,
      Double totalPendingAmount,
      Boolean isRentPaid,
      String rentStatus,
      Integer daysOverdue,
      String dueDate) {
    this.roomRentAmount = roomRentAmount;
    this.totalPendingAmount = totalPendingAmount;
    this.isRentPaid = isRentPaid;
    this.rentStatus = rentStatus;
    this.daysOverdue = daysOverdue;
    this.dueDate = dueDate;
  }

  public Double getRoomRentAmount() {
    return roomRentAmount;
  }

  public void setRoomRentAmount(Double roomRentAmount) {
    this.roomRentAmount = roomRentAmount;
  }

  public Double getTotalPendingAmount() {
    return totalPendingAmount;
  }

  public void setTotalPendingAmount(Double totalPendingAmount) {
    this.totalPendingAmount = totalPendingAmount;
  }

  public Boolean getIsRentPaid() {
    return isRentPaid;
  }

  public void setIsRentPaid(Boolean isRentPaid) {
    this.isRentPaid = isRentPaid;
  }

  public String getRentStatus() {
    return rentStatus;
  }

  public void setRentStatus(String rentStatus) {
    this.rentStatus = rentStatus;
  }

  public Integer getDaysOverdue() {
    return daysOverdue;
  }

  public void setDaysOverdue(Integer daysOverdue) {
    this.daysOverdue = daysOverdue;
  }

  public String getDueDate() {
    return dueDate;
  }

  public void setDueDate(String dueDate) {
    this.dueDate = dueDate;
  }
}