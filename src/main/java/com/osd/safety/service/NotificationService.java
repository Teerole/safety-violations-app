package com.osd.safety.service;

import com.osd.safety.dto.notification.NotificationDto;
import com.osd.safety.entity.Notification;
import com.osd.safety.entity.User;
import com.osd.safety.entity.enums.NotificationType;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.NotificationRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с уведомлениями
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public Page<NotificationDto> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToDto);
    }

    public List<NotificationDto> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public NotificationDto createNotification(Long userId, NotificationType type, 
                                               String title, String message,
                                               String referenceType, Long referenceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .message(message)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .isRead(false)
                .build();

        notification = notificationRepository.save(notification);
        NotificationDto notificationDto = mapToDto(notification);

        // Отправляем через WebSocket
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications",
                notificationDto
        );

        log.info("Создано уведомление для пользователя {}: {}", userId, title);
        return notificationDto;
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Уведомление", "id", notificationId));

        notification.markAsRead();
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        int updated = notificationRepository.markAllAsReadForUser(userId);
        log.info("Помечено как прочитанные {} уведомлений для пользователя {}", updated, userId);
    }

    // Вспомогательные методы для создания уведомлений разных типов
    public void notifyNewRequest(Long specialistId, Long requestId, String serviceName) {
        createNotification(specialistId, NotificationType.NEW_REQUEST,
                "Новая заявка",
                "Получена новая заявка на услугу: " + serviceName,
                "ServiceRequest", requestId);
    }

    public void notifyRequestStatusChange(Long userId, Long requestId, String newStatus) {
        createNotification(userId, NotificationType.REQUEST_STATUS,
                "Статус заявки изменен",
                "Статус вашей заявки изменен на: " + newStatus,
                "ServiceRequest", requestId);
    }

    public void notifyNewMessage(Long userId, String senderName) {
        createNotification(userId, NotificationType.NEW_MESSAGE,
                "Новое сообщение",
                "Вы получили новое сообщение от " + senderName,
                null, null);
    }

    public void notifyNewViolation(Long specialistId, Long violationId, String violationTitle) {
        createNotification(specialistId, NotificationType.NEW_VIOLATION,
                "Новое нарушение",
                "Зарегистрировано новое нарушение: " + violationTitle,
                "Violation", violationId);
    }

    public void notifySosAlert(Long specialistId, Long alertId, String userName) {
        createNotification(specialistId, NotificationType.SOS_ALERT,
                "SOS! Сигнал бедствия!",
                "Сотрудник " + userName + " отправил сигнал SOS!",
                "SosAlert", alertId);
    }

    public void notifyTimerOverdue(Long specialistId, Long timerId, String userName, String taskName) {
        createNotification(specialistId, NotificationType.TIMER_OVERDUE,
                "Просрочен таймер задачи!",
                "Сотрудник " + userName + " не подтвердил безопасность после задачи: " + taskName,
                "TaskTimer", timerId);
    }

    private NotificationDto mapToDto(Notification notification) {
        return NotificationDto.builder()
                .id(notification.getId())
                .userId(notification.getUser().getId())
                .type(notification.getType())
                .typeDisplayName(notification.getType().getDisplayName())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .isRead(notification.getIsRead())
                .referenceType(notification.getReferenceType())
                .referenceId(notification.getReferenceId())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
