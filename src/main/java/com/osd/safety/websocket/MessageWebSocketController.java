package com.osd.safety.websocket;

import com.osd.safety.dto.message.MessageDto;
import com.osd.safety.dto.message.SendMessageRequest;
import com.osd.safety.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

/**
 * WebSocket контроллер для сообщений
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class MessageWebSocketController {

    private final MessageService messageService;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload SendMessageRequest request, SimpMessageHeaderAccessor headerAccessor) {
        // Получаем ID пользователя из сессии
        Long senderId = (Long) headerAccessor.getSessionAttributes().get("userId");
        
        if (senderId != null) {
            MessageDto message = messageService.sendMessage(senderId, request);
            log.info("WebSocket: сообщение отправлено от {} к {}", senderId, request.getReceiverId());
        }
    }
}
