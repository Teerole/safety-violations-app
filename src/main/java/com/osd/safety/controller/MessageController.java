package com.osd.safety.controller;

import com.osd.safety.dto.message.ConversationDto;
import com.osd.safety.dto.message.MessageDto;
import com.osd.safety.dto.message.SendMessageRequest;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Контроллер для работы с сообщениями
 */
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Tag(name = "Сообщения", description = "API для работы с сообщениями")
public class MessageController {

    private final MessageService messageService;

    @GetMapping("/conversations")
    @Operation(summary = "Получить список диалогов")
    public ResponseEntity<List<ConversationDto>> getConversations(@CurrentUser UserPrincipal currentUser) {
        List<ConversationDto> conversations = messageService.getConversations(currentUser.getId());
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Получить историю сообщений с пользователем")
    public ResponseEntity<Page<MessageDto>> getConversation(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long userId,
            Pageable pageable) {
        Page<MessageDto> messages = messageService.getConversation(currentUser.getId(), userId, pageable);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/unread/count")
    @Operation(summary = "Получить количество непрочитанных сообщений")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@CurrentUser UserPrincipal currentUser) {
        long count = messageService.getUnreadCount(currentUser.getId());
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    @PostMapping
    @Operation(summary = "Отправить сообщение")
    public ResponseEntity<MessageDto> sendMessage(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody SendMessageRequest request) {
        MessageDto message = messageService.sendMessage(currentUser.getId(), request);
        return new ResponseEntity<>(message, HttpStatus.CREATED);
    }

    @PostMapping("/{userId}/read")
    @Operation(summary = "Пометить сообщения как прочитанные")
    public ResponseEntity<Void> markAsRead(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long userId) {
        messageService.markAsRead(currentUser.getId(), userId);
        return ResponseEntity.ok().build();
    }
}
