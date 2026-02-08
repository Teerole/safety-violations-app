package com.osd.safety.controller;

import com.osd.safety.dto.safety.CreateSosRequest;
import com.osd.safety.dto.safety.SosAlertDto;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.SosAlertService;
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

import java.util.List;

/**
 * Контроллер для работы с SOS-оповещениями (SHEQSY)
 */
@RestController
@RequestMapping("/api/sos")
@RequiredArgsConstructor
@Tag(name = "SOS", description = "API для работы с SOS-оповещениями")
public class SosAlertController {

    private final SosAlertService sosService;

    @PostMapping
    @Operation(summary = "Отправить SOS-сигнал")
    public ResponseEntity<SosAlertDto> createSosAlert(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateSosRequest request) {
        SosAlertDto alert = sosService.createSosAlert(currentUser.getId(), request);
        return new ResponseEntity<>(alert, HttpStatus.CREATED);
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить активные SOS-оповещения")
    public ResponseEntity<List<SosAlertDto>> getActiveAlerts() {
        List<SosAlertDto> alerts = sosService.getActiveAlerts();
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить историю SOS-оповещений")
    public ResponseEntity<Page<SosAlertDto>> getAllAlerts(Pageable pageable) {
        Page<SosAlertDto> alerts = sosService.getAllAlerts(pageable);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/my")
    @Operation(summary = "Получить мои SOS-оповещения")
    public ResponseEntity<Page<SosAlertDto>> getMyAlerts(
            @CurrentUser UserPrincipal currentUser,
            Pageable pageable) {
        Page<SosAlertDto> alerts = sosService.getAlertsByUser(currentUser.getId(), pageable);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить SOS-оповещение по ID")
    public ResponseEntity<SosAlertDto> getAlertById(@PathVariable Long id) {
        SosAlertDto alert = sosService.getAlertById(id);
        return ResponseEntity.ok(alert);
    }

    @PutMapping("/{id}/respond")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Принять SOS-оповещение в обработку")
    public ResponseEntity<SosAlertDto> respondToAlert(
            @PathVariable Long id,
            @CurrentUser UserPrincipal currentUser) {
        SosAlertDto alert = sosService.respondToAlert(id, currentUser.getId());
        return ResponseEntity.ok(alert);
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Закрыть SOS-оповещение")
    public ResponseEntity<SosAlertDto> resolveAlert(@PathVariable Long id) {
        SosAlertDto alert = sosService.resolveAlert(id);
        return ResponseEntity.ok(alert);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Отменить свой SOS-сигнал")
    public ResponseEntity<SosAlertDto> cancelAlert(
            @PathVariable Long id,
            @CurrentUser UserPrincipal currentUser) {
        SosAlertDto alert = sosService.cancelAlert(id, currentUser.getId());
        return ResponseEntity.ok(alert);
    }
}
