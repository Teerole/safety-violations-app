package com.osd.safety.service;

import com.osd.safety.dto.safety.CreateSosRequest;
import com.osd.safety.dto.safety.SosAlertDto;
import com.osd.safety.entity.SosAlert;
import com.osd.safety.entity.User;
import com.osd.safety.entity.enums.SosStatus;
import com.osd.safety.exception.BadRequestException;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.SosAlertRepository;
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
 * Сервис для работы с SOS-оповещениями (SHEQSY)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SosAlertService {

    private final SosAlertRepository sosRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public SosAlertDto createSosAlert(Long userId, CreateSosRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        SosAlert alert = SosAlert.builder()
                .user(user)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .address(request.getAddress())
                .description(request.getDescription())
                .status(SosStatus.ACTIVE)
                .build();

        alert = sosRepository.save(alert);
        SosAlertDto alertDto = mapToDto(alert);

        // Отправляем SOS-оповещение через WebSocket
        messagingTemplate.convertAndSend("/topic/sos", alertDto);

        log.warn("SOS ALERT! Пользователь {} отправил сигнал бедствия!", user.getEmail());
        return alertDto;
    }

    public List<SosAlertDto> getActiveAlerts() {
        return sosRepository.findActiveAlerts().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Page<SosAlertDto> getAllAlerts(Pageable pageable) {
        return sosRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::mapToDto);
    }

    public Page<SosAlertDto> getAlertsByUser(Long userId, Pageable pageable) {
        return sosRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::mapToDto);
    }

    public SosAlertDto getAlertById(Long id) {
        SosAlert alert = sosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SOS-оповещение", "id", id));
        return mapToDto(alert);
    }

    @Transactional
    public SosAlertDto respondToAlert(Long alertId, Long responderId) {
        SosAlert alert = sosRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("SOS-оповещение", "id", alertId));

        if (alert.getStatus() != SosStatus.ACTIVE) {
            throw new BadRequestException("SOS-оповещение уже обрабатывается");
        }

        User responder = userRepository.findById(responderId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", responderId));

        alert.respond(responder);
        alert = sosRepository.save(alert);
        SosAlertDto alertDto = mapToDto(alert);

        // Уведомляем через WebSocket
        messagingTemplate.convertAndSend("/topic/sos", alertDto);
        messagingTemplate.convertAndSendToUser(
                alert.getUser().getId().toString(),
                "/queue/sos",
                alertDto
        );

        log.info("SOS #{} принят в обработку специалистом {}", alertId, responder.getEmail());
        return alertDto;
    }

    @Transactional
    public SosAlertDto resolveAlert(Long alertId) {
        SosAlert alert = sosRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("SOS-оповещение", "id", alertId));

        alert.resolve();
        alert = sosRepository.save(alert);
        SosAlertDto alertDto = mapToDto(alert);

        // Уведомляем через WebSocket
        messagingTemplate.convertAndSend("/topic/sos", alertDto);

        log.info("SOS #{} разрешен", alertId);
        return alertDto;
    }

    @Transactional
    public SosAlertDto cancelAlert(Long alertId, Long userId) {
        SosAlert alert = sosRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("SOS-оповещение", "id", alertId));

        if (!alert.getUser().getId().equals(userId)) {
            throw new BadRequestException("Вы не можете отменить чужой SOS-сигнал");
        }

        alert.cancel();
        alert = sosRepository.save(alert);
        SosAlertDto alertDto = mapToDto(alert);

        // Уведомляем через WebSocket
        messagingTemplate.convertAndSend("/topic/sos", alertDto);

        log.info("SOS #{} отменен пользователем", alertId);
        return alertDto;
    }

    private SosAlertDto mapToDto(SosAlert alert) {
        return SosAlertDto.builder()
                .id(alert.getId())
                .userId(alert.getUser().getId())
                .userName(alert.getUser().getFullName())
                .userPhone(alert.getUser().getPhone())
                .latitude(alert.getLatitude())
                .longitude(alert.getLongitude())
                .address(alert.getAddress())
                .status(alert.getStatus())
                .statusDisplayName(alert.getStatus().getDisplayName())
                .description(alert.getDescription())
                .responderId(alert.getResponder() != null ? alert.getResponder().getId() : null)
                .responderName(alert.getResponder() != null ? alert.getResponder().getFullName() : null)
                .createdAt(alert.getCreatedAt())
                .respondedAt(alert.getRespondedAt())
                .resolvedAt(alert.getResolvedAt())
                .build();
    }
}
