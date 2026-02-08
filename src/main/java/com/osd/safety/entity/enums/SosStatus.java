package com.osd.safety.entity.enums;

/**
 * Статус SOS-оповещения
 */
public enum SosStatus {
    ACTIVE("Активен"),
    IN_PROGRESS("В обработке"),
    RESOLVED("Разрешен"),
    CANCELLED("Отменен");

    private final String displayName;

    SosStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
