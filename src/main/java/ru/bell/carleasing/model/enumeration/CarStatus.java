package ru.bell.carleasing.model.enumeration;

public enum CarStatus {
    AVAILABLE("доступен"),
    IN_LEASING("в лизинге");

    private final String displayName;

    CarStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
