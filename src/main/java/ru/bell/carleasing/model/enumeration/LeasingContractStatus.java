package ru.bell.carleasing.model.enumeration;

public enum LeasingContractStatus {
    ACTIVE("активен"),
    CLOSED("закрыт");

    private final String displayName;

    LeasingContractStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
