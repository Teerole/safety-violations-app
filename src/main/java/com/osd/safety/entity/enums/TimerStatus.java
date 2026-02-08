package com.osd.safety.entity.enums;

/**
 * Статус таймера задачи
 */
public enum TimerStatus {
    ACTIVE("Активен"),
    CONFIRMED("Подтвержден"),
    OVERDUE("Просрочен"),
    CANCELLED("Отменен");

    private final String displayName;

    TimerStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
