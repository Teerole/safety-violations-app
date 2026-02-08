package com.osd.safety.controller;

import com.osd.safety.dto.reference.CreateReferenceInfoRequest;
import com.osd.safety.dto.reference.ReferenceInfoDto;
import com.osd.safety.service.ReferenceInfoService;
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
 * Контроллер для работы со справочной информацией
 */
@RestController
@RequestMapping("/api/reference")
@RequiredArgsConstructor
@Tag(name = "Справочная информация", description = "API для работы со справочной информацией")
public class ReferenceInfoController {

    private final ReferenceInfoService referenceInfoService;

    @GetMapping
    @Operation(summary = "Получить справочную информацию")
    public ResponseEntity<Page<ReferenceInfoDto>> getAllReferenceInfo(Pageable pageable) {
        Page<ReferenceInfoDto> info = referenceInfoService.getAllReferenceInfo(pageable);
        return ResponseEntity.ok(info);
    }

    @GetMapping("/categories")
    @Operation(summary = "Получить список категорий")
    public ResponseEntity<List<String>> getAllCategories() {
        List<String> categories = referenceInfoService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Получить справочную информацию по категории")
    public ResponseEntity<Page<ReferenceInfoDto>> getByCategory(
            @PathVariable String category,
            Pageable pageable) {
        Page<ReferenceInfoDto> info = referenceInfoService.getReferenceInfoByCategory(category, pageable);
        return ResponseEntity.ok(info);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить справочную информацию по ID")
    public ResponseEntity<ReferenceInfoDto> getReferenceInfoById(@PathVariable Long id) {
        ReferenceInfoDto info = referenceInfoService.getReferenceInfoById(id);
        return ResponseEntity.ok(info);
    }

    @GetMapping("/search")
    @Operation(summary = "Поиск справочной информации")
    public ResponseEntity<Page<ReferenceInfoDto>> searchReferenceInfo(
            @RequestParam String query,
            Pageable pageable) {
        Page<ReferenceInfoDto> info = referenceInfoService.searchReferenceInfo(query, pageable);
        return ResponseEntity.ok(info);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать справочную информацию (только админ)")
    public ResponseEntity<ReferenceInfoDto> createReferenceInfo(
            @Valid @RequestBody CreateReferenceInfoRequest request) {
        ReferenceInfoDto info = referenceInfoService.createReferenceInfo(request);
        return new ResponseEntity<>(info, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Обновить справочную информацию (только админ)")
    public ResponseEntity<ReferenceInfoDto> updateReferenceInfo(
            @PathVariable Long id,
            @Valid @RequestBody CreateReferenceInfoRequest request) {
        ReferenceInfoDto info = referenceInfoService.updateReferenceInfo(id, request);
        return ResponseEntity.ok(info);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить справочную информацию (только админ)")
    public ResponseEntity<Void> deleteReferenceInfo(@PathVariable Long id) {
        referenceInfoService.deleteReferenceInfo(id);
        return ResponseEntity.noContent().build();
    }
}
