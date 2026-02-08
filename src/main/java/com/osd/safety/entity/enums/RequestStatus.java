package com.osd.safety.entity.enums;

/**
 * Статусы заявки на услугу
 */
public enum RequestStatus {
    PENDING("Ожидает"),
    ACCEPTED("Принята"),
    IN_PROGRESS("В работе"),
    COMPLETED("Выполнена"),
    REJECTED("Отклонена"),
    CANCELLED("Отменена");

    private final String displayName;

    RequestStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
