package com.osd.safety.service;

import com.osd.safety.dto.safety.CreateTimerRequest;
import com.osd.safety.dto.safety.SafetyConfirmationDto;
import com.osd.safety.dto.safety.TaskTimerDto;
import com.osd.safety.entity.SafetyConfirmation;
import com.osd.safety.entity.TaskTimer;
import com.osd.safety.entity.User;
import com.osd.safety.entity.enums.TimerStatus;
import com.osd.safety.exception.BadRequestException;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.SafetyConfirmationRepository;
import com.osd.safety.repository.TaskTimerRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с таймерами задач (SHEQSY)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TaskTimerService {

    private final TaskTimerRepository timerRepository;
    private final SafetyConfirmationRepository confirmationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public TaskTimerDto createTimer(Long userId, CreateTimerRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        LocalDateTime now = LocalDateTime.now();
        TaskTimer timer = TaskTimer.builder()
                .user(user)
                .taskName(request.getTaskName())
                .description(request.getDescription())
                .durationMinutes(request.getDurationMinutes())
                .status(TimerStatus.ACTIVE)
                .startedAt(now)
                .expectedEndAt(now.plusMinutes(request.getDurationMinutes()))
                .build();

        timer = timerRepository.save(timer);
        TaskTimerDto timerDto = mapToDto(timer);

        // Уведомляем через WebSocket
        messagingTemplate.convertAndSend("/topic/timers", timerDto);

        log.info("Создан таймер задачи: {} для пользователя {}, время: {} минут", 
                timer.getTaskName(), user.getEmail(), request.getDurationMinutes());
        return timerDto;
    }

    public List<TaskTimerDto> getMyActiveTimers(Long userId) {
        return timerRepository.findByUserIdAndStatusOrderByExpectedEndAtAsc(userId, TimerStatus.ACTIVE)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Page<TaskTimerDto> getMyTimers(Long userId, Pageable pageable) {
        return timerRepository.findByUserIdOrderByStartedAtDesc(userId, pageable).map(this::mapToDto);
    }

    public List<TaskTimerDto> getMonitoredTimers(List<Long> userIds) {
        return timerRepository.findActiveTimersForUsers(userIds).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<TaskTimerDto> getOverdueTimers() {
        return timerRepository.findOverdueTimers(LocalDateTime.now()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public TaskTimerDto getTimerById(Long id) {
        TaskTimer timer = timerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Таймер", "id", id));
        return mapToDto(timer);
    }

    @Transactional
    public TaskTimerDto confirmTimer(Long timerId, Long userId, BigDecimal latitude, BigDecimal longitude, String notes) {
        TaskTimer timer = timerRepository.findById(timerId)
                .orElseThrow(() -> new ResourceNotFoundException("Таймер", "id", timerId));

        if (!timer.getUser().getId().equals(userId)) {
            throw new BadRequestException("Вы не можете подтвердить чужой таймер");
        }

        if (timer.getStatus() != TimerStatus.ACTIVE && timer.getStatus() != TimerStatus.OVERDUE) {
            throw new BadRequestException("Таймер уже подтвержден или отменен");
        }

        User user = timer.getUser();

        // Создаем подтверждение безопасности
        SafetyConfirmation confirmation = SafetyConfirmation.builder()
                .user(user)
                .timer(timer)
                .confirmationType("TIMER_CONFIRMATION")
                .latitude(latitude)
                .longitude(longitude)
                .notes(notes)
                .build();
        confirmationRepository.save(confirmation);

        timer.confirm();
        timer = timerRepository.save(timer);
        TaskTimerDto timerDto = mapToDto(timer);

        // Уведомляем через WebSocket
        messagingTemplate.convertAndSend("/topic/timers", timerDto);

        log.info("Таймер #{} подтвержден пользователем {}", timerId, user.getEmail());
        return timerDto;
    }

    @Transactional
    public TaskTimerDto cancelTimer(Long timerId, Long userId) {
        TaskTimer timer = timerRepository.findById(timerId)
                .orElseThrow(() -> new ResourceNotFoundException("Таймер", "id", timerId));

        if (!timer.getUser().getId().equals(userId)) {
            throw new BadRequestException("Вы не можете отменить чужой таймер");
        }

        timer.cancel();
        timer = timerRepository.save(timer);
        TaskTimerDto timerDto = mapToDto(timer);

        // Уведомляем через WebSocket
        messagingTemplate.convertAndSend("/topic/timers", timerDto);

        log.info("Таймер #{} отменен", timerId);
        return timerDto;
    }

    /**
     * Проверка просроченных таймеров каждую минуту
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void checkOverdueTimers() {
        List<TaskTimer> overdueTimers = timerRepository.findOverdueTimers(LocalDateTime.now());
        
        for (TaskTimer timer : overdueTimers) {
            timer.markOverdue();
            timerRepository.save(timer);

            TaskTimerDto timerDto = mapToDto(timer);
            
            // Отправляем уведомление о просрочке
            messagingTemplate.convertAndSend("/topic/timers/overdue", timerDto);

            log.warn("Таймер #{} просрочен! Пользователь: {}", timer.getId(), timer.getUser().getEmail());
        }
    }

    public Page<SafetyConfirmationDto> getMyConfirmations(Long userId, Pageable pageable) {
        return confirmationRepository.findByUserIdOrderByConfirmedAtDesc(userId, pageable)
                .map(this::mapConfirmationToDto);
    }

    private SafetyConfirmationDto mapConfirmationToDto(SafetyConfirmation confirmation) {
        return SafetyConfirmationDto.builder()
                .id(confirmation.getId())
                .userId(confirmation.getUser().getId())
                .userName(confirmation.getUser().getFullName())
                .timerId(confirmation.getTimer() != null ? confirmation.getTimer().getId() : null)
                .timerTaskName(confirmation.getTimer() != null ? confirmation.getTimer().getTaskName() : null)
                .confirmationType(confirmation.getConfirmationType())
                .latitude(confirmation.getLatitude())
                .longitude(confirmation.getLongitude())
                .notes(confirmation.getNotes())
                .confirmedAt(confirmation.getConfirmedAt())
                .build();
    }

    private TaskTimerDto mapToDto(TaskTimer timer) {
        return TaskTimerDto.builder()
                .id(timer.getId())
                .userId(timer.getUser().getId())
                .userName(timer.getUser().getFullName())
                .taskName(timer.getTaskName())
                .description(timer.getDescription())
                .durationMinutes(timer.getDurationMinutes())
                .status(timer.getStatus())
                .statusDisplayName(timer.getStatus().getDisplayName())
                .startedAt(timer.getStartedAt())
                .expectedEndAt(timer.getExpectedEndAt())
                .confirmedAt(timer.getConfirmedAt())
                .isOverdue(timer.isOverdue())
                .build();
    }
}
