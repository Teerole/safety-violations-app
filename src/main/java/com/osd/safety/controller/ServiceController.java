package com.osd.safety.controller;

import com.osd.safety.dto.service.CreateServiceRequest;
import com.osd.safety.dto.service.ServiceDto;
import com.osd.safety.service.ServiceService;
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
 * Контроллер для работы с услугами
 */
@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
@Tag(name = "Услуги", description = "API для работы с услугами")
public class ServiceController {

    private final ServiceService serviceService;

    @GetMapping
    @Operation(summary = "Получить список активных услуг")
    public ResponseEntity<List<ServiceDto>> getActiveServices() {
        List<ServiceDto> services = serviceService.getAllActiveServices();
        return ResponseEntity.ok(services);
    }

    @GetMapping("/paged")
    @Operation(summary = "Получить список активных услуг (с пагинацией)")
    public ResponseEntity<Page<ServiceDto>> getActiveServicesPaged(Pageable pageable) {
        Page<ServiceDto> services = serviceService.getActiveServices(pageable);
        return ResponseEntity.ok(services);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить все услуги (только админ)")
    public ResponseEntity<Page<ServiceDto>> getAllServices(Pageable pageable) {
        Page<ServiceDto> services = serviceService.getAllServices(pageable);
        return ResponseEntity.ok(services);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить услугу по ID")
    public ResponseEntity<ServiceDto> getServiceById(@PathVariable Long id) {
        ServiceDto service = serviceService.getServiceById(id);
        return ResponseEntity.ok(service);
    }

    @GetMapping("/search")
    @Operation(summary = "Поиск услуг")
    public ResponseEntity<Page<ServiceDto>> searchServices(
            @RequestParam String query,
            Pageable pageable) {
        Page<ServiceDto> services = serviceService.searchServices(query, pageable);
        return ResponseEntity.ok(services);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать услугу (только админ)")
    public ResponseEntity<ServiceDto> createService(@Valid @RequestBody CreateServiceRequest request) {
        ServiceDto service = serviceService.createService(request);
        return new ResponseEntity<>(service, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Обновить услугу (только админ)")
    public ResponseEntity<ServiceDto> updateService(
            @PathVariable Long id,
            @Valid @RequestBody CreateServiceRequest request) {
        ServiceDto service = serviceService.updateService(id, request);
        return ResponseEntity.ok(service);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить услугу (только админ)")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        serviceService.deleteService(id);
        return ResponseEntity.noContent().build();
    }
}
