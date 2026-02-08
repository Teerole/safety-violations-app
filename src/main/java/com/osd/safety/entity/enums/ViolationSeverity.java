package com.osd.safety.entity.enums;

/**
 * Уровень серьезности нарушения
 */
public enum ViolationSeverity {
    LOW("Низкий"),
    MEDIUM("Средний"),
    HIGH("Высокий"),
    CRITICAL("Критический");

    private final String displayName;

    ViolationSeverity(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
