package com.tribe.onecolive.controller.tenant;

public class UpdateTenantRent {
    private Long tenantId;
    private double roomRentAmount;
    private double totalPendingAmount;
    private boolean isRentPaid;

    // Getters and setters
    public Long getTenantId() {
        return tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public double getRoomRentAmount() {
        return roomRentAmount;
    }
    public void setRoomRentAmount(double roomRentAmount) {
        this.roomRentAmount = roomRentAmount;
    }
    public double getTotalPendingAmount() {
        return totalPendingAmount;
    }
    public void setTotalPendingAmount(double totalPendingAmount) {
        this.totalPendingAmount = totalPendingAmount;
    }
    public boolean getIsRentPaid() {
        return isRentPaid;
    }
    public void setIsRentPaid(boolean isRentPaid) {
        this.isRentPaid = isRentPaid;
    }
}
