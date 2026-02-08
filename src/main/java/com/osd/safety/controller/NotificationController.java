package com.osd.safety.controller;

import com.osd.safety.dto.notification.NotificationDto;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Контроллер для работы с уведомлениями
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Уведомления", description = "API для работы с уведомлениями")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Получить все уведомления")
    public ResponseEntity<Page<NotificationDto>> getNotifications(
            @CurrentUser UserPrincipal currentUser,
            Pageable pageable) {
        Page<NotificationDto> notifications = notificationService.getNotifications(
                currentUser.getId(), pageable);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread")
    @Operation(summary = "Получить непрочитанные уведомления")
    public ResponseEntity<List<NotificationDto>> getUnreadNotifications(
            @CurrentUser UserPrincipal currentUser) {
        List<NotificationDto> notifications = notificationService.getUnreadNotifications(
                currentUser.getId());
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread/count")
    @Operation(summary = "Получить количество непрочитанных уведомлений")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@CurrentUser UserPrincipal currentUser) {
        long count = notificationService.getUnreadCount(currentUser.getId());
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "Пометить уведомление как прочитанное")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/read-all")
    @Operation(summary = "Пометить все уведомления как прочитанные")
    public ResponseEntity<Void> markAllAsRead(@CurrentUser UserPrincipal currentUser) {
        notificationService.markAllAsRead(currentUser.getId());
        return ResponseEntity.ok().build();
    }
}
