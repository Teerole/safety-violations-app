package com.osd.safety.service;

import com.osd.safety.dto.message.ConversationDto;
import com.osd.safety.dto.message.MessageDto;
import com.osd.safety.dto.message.SendMessageRequest;
import com.osd.safety.entity.Message;
import com.osd.safety.entity.User;
import com.osd.safety.exception.BadRequestException;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.MessageRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с сообщениями
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public Page<MessageDto> getConversation(Long userId1, Long userId2, Pageable pageable) {
        return messageRepository.findConversation(userId1, userId2, pageable)
                .map(this::mapToDto);
    }

    public List<ConversationDto> getConversations(Long userId) {
        List<Object> partners = messageRepository.findConversationPartners(userId);
        List<ConversationDto> conversations = new ArrayList<>();

        for (Object partner : partners) {
            if (partner instanceof User user) {
                // Получаем последнее сообщение
                Page<Message> lastMessages = messageRepository.findConversation(
                        userId, user.getId(), Pageable.ofSize(1));
                
                Message lastMessage = lastMessages.hasContent() ? lastMessages.getContent().get(0) : null;

                // Считаем непрочитанные
                long unreadCount = messageRepository.countUnreadMessages(userId);

                conversations.add(ConversationDto.builder()
                        .partnerId(user.getId())
                        .partnerName(user.getFullName())
                        .partnerAvatarUrl(user.getAvatarUrl())
                        .lastMessage(lastMessage != null ? lastMessage.getContent() : null)
                        .lastMessageAt(lastMessage != null ? lastMessage.getCreatedAt() : null)
                        .unreadCount(unreadCount)
                        .build());
            }
        }

        return conversations.stream()
                .sorted((c1, c2) -> {
                    if (c1.getLastMessageAt() == null) return 1;
                    if (c2.getLastMessageAt() == null) return -1;
                    return c2.getLastMessageAt().compareTo(c1.getLastMessageAt());
                })
                .collect(Collectors.toList());
    }

    public long getUnreadCount(Long userId) {
        return messageRepository.countUnreadMessages(userId);
    }

    @Transactional
    public MessageDto sendMessage(Long senderId, SendMessageRequest request) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", senderId));

        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", request.getReceiverId()));

        if (senderId.equals(request.getReceiverId())) {
            throw new BadRequestException("Нельзя отправить сообщение самому себе");
        }

        Message message = Message.builder()
                .sender(sender)
                .receiver(receiver)
                .content(request.getContent())
                .isRead(false)
                .build();

        message = messageRepository.save(message);
        MessageDto messageDto = mapToDto(message);

        // Отправляем через WebSocket
        messagingTemplate.convertAndSendToUser(
                receiver.getId().toString(),
                "/queue/messages",
                messageDto
        );

        log.info("Сообщение от {} к {}", sender.getEmail(), receiver.getEmail());
        return messageDto;
    }

    @Transactional
    public void markAsRead(Long userId, Long partnerId) {
        int updated = messageRepository.markMessagesAsRead(userId, partnerId);
        log.info("Помечено как прочитанные {} сообщений", updated);
    }

    private MessageDto mapToDto(Message message) {
        return MessageDto.builder()
                .id(message.getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getFullName())
                .receiverId(message.getReceiver().getId())
                .receiverName(message.getReceiver().getFullName())
                .content(message.getContent())
                .isRead(message.getIsRead())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
