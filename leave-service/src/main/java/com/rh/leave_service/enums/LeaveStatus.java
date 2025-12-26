package com.rh.leave_service.enums;

public enum LeaveStatus {
    EN_ATTENTE("En attente"),
    APPROUVE("Approuvé"),
    REJETE("Rejeté");

    private final String displayName;

    LeaveStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
