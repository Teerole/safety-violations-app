package com.osd.safety.dto.notification;

import com.osd.safety.entity.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO уведомления
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private Long id;
    private Long userId;
    private NotificationType type;
    private String typeDisplayName;
    private String title;
    private String message;
    private Boolean isRead;
    private String referenceType;
    private Long referenceId;
    private LocalDateTime createdAt;
}
