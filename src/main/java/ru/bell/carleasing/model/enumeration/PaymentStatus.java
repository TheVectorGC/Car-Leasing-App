package ru.bell.carleasing.model.enumeration;

public enum PaymentStatus {
    PAID("оплачен"),
    UNPAID("не оплачен");

    private final String displayName;

    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
