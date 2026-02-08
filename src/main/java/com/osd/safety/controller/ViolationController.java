package com.osd.safety.controller;

import com.osd.safety.dto.violation.CreateViolationRequest;
import com.osd.safety.dto.violation.ViolationCategoryDto;
import com.osd.safety.dto.violation.ViolationDto;
import com.osd.safety.entity.enums.ViolationSeverity;
import com.osd.safety.entity.enums.ViolationStatus;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.ViolationService;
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
 * Контроллер для работы с нарушениями
 */
@RestController
@RequestMapping("/api/violations")
@RequiredArgsConstructor
@Tag(name = "Нарушения", description = "API для работы с нарушениями безопасности")
public class ViolationController {

    private final ViolationService violationService;

    @GetMapping("/categories")
    @Operation(summary = "Получить категории нарушений")
    public ResponseEntity<List<ViolationCategoryDto>> getCategories() {
        List<ViolationCategoryDto> categories = violationService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить все нарушения")
    public ResponseEntity<Page<ViolationDto>> getAllViolations(Pageable pageable) {
        Page<ViolationDto> violations = violationService.getAllViolations(pageable);
        return ResponseEntity.ok(violations);
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить активные нарушения")
    public ResponseEntity<Page<ViolationDto>> getActiveViolations(Pageable pageable) {
        Page<ViolationDto> violations = violationService.getActiveViolations(pageable);
        return ResponseEntity.ok(violations);
    }

    @GetMapping("/my")
    @Operation(summary = "Получить мои нарушения")
    public ResponseEntity<Page<ViolationDto>> getMyViolations(
            @CurrentUser UserPrincipal currentUser,
            Pageable pageable) {
        Page<ViolationDto> violations = violationService.getViolationsByReporter(
                currentUser.getId(), pageable);
        return ResponseEntity.ok(violations);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить нарушения по статусу")
    public ResponseEntity<Page<ViolationDto>> getViolationsByStatus(
            @PathVariable ViolationStatus status,
            Pageable pageable) {
        Page<ViolationDto> violations = violationService.getViolationsByStatus(status, pageable);
        return ResponseEntity.ok(violations);
    }

    @GetMapping("/severity/{severity}")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить нарушения по серьезности")
    public ResponseEntity<Page<ViolationDto>> getViolationsBySeverity(
            @PathVariable ViolationSeverity severity,
            Pageable pageable) {
        Page<ViolationDto> violations = violationService.getViolationsBySeverity(severity, pageable);
        return ResponseEntity.ok(violations);
    }

    @GetMapping("/category/{categoryId}")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Получить нарушения по категории")
    public ResponseEntity<Page<ViolationDto>> getViolationsByCategory(
            @PathVariable Long categoryId,
            Pageable pageable) {
        Page<ViolationDto> violations = violationService.getViolationsByCategory(categoryId, pageable);
        return ResponseEntity.ok(violations);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить нарушение по ID")
    public ResponseEntity<ViolationDto> getViolationById(@PathVariable Long id) {
        ViolationDto violation = violationService.getViolationById(id);
        return ResponseEntity.ok(violation);
    }

    @PostMapping
    @Operation(summary = "Создать отчет о нарушении")
    public ResponseEntity<ViolationDto> createViolation(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateViolationRequest request) {
        ViolationDto violation = violationService.createViolation(currentUser.getId(), request);
        return new ResponseEntity<>(violation, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status/{status}")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Изменить статус нарушения")
    public ResponseEntity<ViolationDto> updateViolationStatus(
            @PathVariable Long id,
            @PathVariable ViolationStatus status) {
        ViolationDto violation = violationService.updateViolationStatus(id, status);
        return ResponseEntity.ok(violation);
    }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать категорию нарушений (только админ)")
    public ResponseEntity<ViolationCategoryDto> createCategory(
            @Valid @RequestBody ViolationCategoryDto dto) {
        ViolationCategoryDto category = violationService.createCategory(dto);
        return new ResponseEntity<>(category, HttpStatus.CREATED);
    }
}
