package com.osd.safety.controller;

import com.osd.safety.dto.safety.CreateTimerRequest;
import com.osd.safety.dto.safety.SafetyConfirmationDto;
import com.osd.safety.dto.safety.TaskTimerDto;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.TaskTimerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Контроллер для работы с таймерами задач (SHEQSY)
 */
@RestController
@RequestMapping("/api/timers")
@RequiredArgsConstructor
@Tag(name = "Таймеры", description = "API для работы с таймерами задач")
public class TaskTimerController {

    private final TaskTimerService timerService;

    @PostMapping
    @Operation(summary = "Создать таймер задачи")
    public ResponseEntity<TaskTimerDto> createTimer(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateTimerRequest request) {
        TaskTimerDto timer = timerService.createTimer(currentUser.getId(), request);
        return new ResponseEntity<>(timer, HttpStatus.CREATED);
    }

    @GetMapping("/my")
    @Operation(summary = "Получить мои активные таймеры")
    public ResponseEntity<List<TaskTimerDto>> getMyActiveTimers(@CurrentUser UserPrincipal currentUser) {
        List<TaskTimerDto> timers = timerService.getMyActiveTimers(currentUser.getId());
        return ResponseEntity.ok(timers);
    }

    @GetMapping("/my/active")
    @Operation(summary = "Получить мои активные таймеры (алиас)")
    public ResponseEntity<List<TaskTimerDto>> getMyActiveTimersAlias(@CurrentUser UserPrincipal currentUser) {
        return getMyActiveTimers(currentUser);
    }

    @GetMapping("/my/history")
    @Operation(summary = "Получить историю моих таймеров")
    public ResponseEntity<Page<TaskTimerDto>> getMyTimers(
            @CurrentUser UserPrincipal currentUser,
            Pageable pageable) {
        Page<TaskTimerDto> timers = timerService.getMyTimers(currentUser.getId(), pageable);
        return ResponseEntity.ok(timers);
    }

    @GetMapping("/monitored")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить таймеры подопечных")
    public ResponseEntity<List<TaskTimerDto>> getMonitoredTimers(@RequestParam List<Long> userIds) {
        List<TaskTimerDto> timers = timerService.getMonitoredTimers(userIds);
        return ResponseEntity.ok(timers);
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить просроченные таймеры")
    public ResponseEntity<List<TaskTimerDto>> getOverdueTimers() {
        List<TaskTimerDto> timers = timerService.getOverdueTimers();
        return ResponseEntity.ok(timers);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить таймер по ID")
    public ResponseEntity<TaskTimerDto> getTimerById(@PathVariable Long id) {
        TaskTimerDto timer = timerService.getTimerById(id);
        return ResponseEntity.ok(timer);
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "Подтвердить безопасность")
    public ResponseEntity<TaskTimerDto> confirmTimer(
            @PathVariable Long id,
            @CurrentUser UserPrincipal currentUser,
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) String notes) {
        TaskTimerDto timer = timerService.confirmTimer(id, currentUser.getId(), latitude, longitude, notes);
        return ResponseEntity.ok(timer);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Отменить таймер")
    public ResponseEntity<TaskTimerDto> cancelTimer(
            @PathVariable Long id,
            @CurrentUser UserPrincipal currentUser) {
        TaskTimerDto timer = timerService.cancelTimer(id, currentUser.getId());
        return ResponseEntity.ok(timer);
    }

    @GetMapping("/confirmations/my")
    @Operation(summary = "Получить историю подтверждений безопасности")
    public ResponseEntity<Page<SafetyConfirmationDto>> getMyConfirmations(
            @CurrentUser UserPrincipal currentUser,
            Pageable pageable) {
        Page<SafetyConfirmationDto> confirmations = timerService.getMyConfirmations(currentUser.getId(), pageable);
        return ResponseEntity.ok(confirmations);
    }
}
