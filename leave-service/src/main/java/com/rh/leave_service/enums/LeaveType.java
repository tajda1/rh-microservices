package com.rh.leave_service.enums;

public enum LeaveType {
    CONGES_PAYES("Congés payés"),
    CONGE_MALADIE("Congé maladie"),
    CONGE_MATERNITE("Congé maternité"),
    CONGE_PATERNITE("Congé paternité"),
    CONGE_PERSONNEL("Congé personnel"),
    FORMATION("Formation");

    private final String displayName;

    LeaveType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
