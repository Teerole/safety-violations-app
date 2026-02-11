package com.osd.safety.controller;

import com.osd.safety.dto.request.CreateServiceRequestDto;
import com.osd.safety.dto.request.ServiceRequestDto;
import com.osd.safety.dto.request.UpdateRequestStatusDto;
import com.osd.safety.entity.enums.RequestStatus;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.ServiceRequestService;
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

/**
 * Контроллер для работы с заявками на услуги
 */
@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
@Tag(name = "Заявки", description = "API для работы с заявками на услуги")
public class ServiceRequestController {

    private final ServiceRequestService requestService;

    @GetMapping("/my")
    @Operation(summary = "Получить мои заявки")
    public ResponseEntity<Page<ServiceRequestDto>> getMyRequests(
            @CurrentUser UserPrincipal currentUser,
            @RequestParam(required = false) RequestStatus status,
            Pageable pageable) {
        Page<ServiceRequestDto> requests = requestService.getMyRequests(currentUser.getId(), status, pageable);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить все заявки (для админа/специалиста)")
    public ResponseEntity<Page<ServiceRequestDto>> getAllRequests(Pageable pageable) {
        Page<ServiceRequestDto> requests = requestService.getAllRequests(pageable);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/incoming")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить входящие заявки (для специалиста)")
    public ResponseEntity<Page<ServiceRequestDto>> getIncomingRequests(
            @CurrentUser UserPrincipal currentUser,
            Pageable pageable) {
        Page<ServiceRequestDto> requests = requestService.getIncomingRequests(currentUser.getId(), pageable);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить ожидающие заявки без специалиста")
    public ResponseEntity<Page<ServiceRequestDto>> getPendingRequests(Pageable pageable) {
        Page<ServiceRequestDto> requests = requestService.getPendingRequests(pageable);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить заявки по статусу")
    public ResponseEntity<Page<ServiceRequestDto>> getRequestsByStatus(
            @PathVariable RequestStatus status,
            Pageable pageable) {
        Page<ServiceRequestDto> requests = requestService.getRequestsByStatus(status, pageable);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить заявку по ID")
    public ResponseEntity<ServiceRequestDto> getRequestById(@PathVariable Long id) {
        ServiceRequestDto request = requestService.getRequestById(id);
        return ResponseEntity.ok(request);
    }

    @PostMapping
    @Operation(summary = "Создать заявку на услугу")
    public ResponseEntity<ServiceRequestDto> createRequest(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateServiceRequestDto dto) {
        ServiceRequestDto request = requestService.createRequest(currentUser.getId(), dto);
        return new ResponseEntity<>(request, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Принять заявку (для специалиста)")
    public ResponseEntity<ServiceRequestDto> acceptRequest(
            @PathVariable Long id,
            @CurrentUser UserPrincipal currentUser) {
        ServiceRequestDto request = requestService.acceptRequest(id, currentUser.getId());
        return ResponseEntity.ok(request);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Изменить статус заявки")
    public ResponseEntity<ServiceRequestDto> updateStatus(
            @PathVariable Long id,
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody UpdateRequestStatusDto dto) {
        ServiceRequestDto request = requestService.updateStatus(id, currentUser.getId(), dto);
        return ResponseEntity.ok(request);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Отменить заявку")
    public ResponseEntity<ServiceRequestDto> cancelRequest(
            @PathVariable Long id,
            @CurrentUser UserPrincipal currentUser) {
        ServiceRequestDto request = requestService.cancelRequest(id, currentUser.getId());
        return ResponseEntity.ok(request);
    }
}
