package com.osd.safety.entity.enums;

/**
 * Статус нарушения
 */
public enum ViolationStatus {
    REPORTED("Зарегистрировано"),
    UNDER_REVIEW("На рассмотрении"),
    IN_PROGRESS("Устраняется"),
    RESOLVED("Устранено"),
    CLOSED("Закрыто");

    private final String displayName;

    ViolationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
