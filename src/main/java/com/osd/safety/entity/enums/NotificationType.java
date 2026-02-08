package com.osd.safety.entity.enums;

/**
 * Типы уведомлений
 */
public enum NotificationType {
    NEW_REQUEST("Новая заявка"),
    REQUEST_STATUS("Статус заявки"),
    NEW_MESSAGE("Новое сообщение"),
    NEW_VIOLATION("Новое нарушение"),
    SOS_ALERT("SOS сигнал"),
    TIMER_OVERDUE("Просрочен таймер"),
    SAFETY_REMINDER("Напоминание о безопасности"),
    SYSTEM("Системное уведомление");

    private final String displayName;

    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
