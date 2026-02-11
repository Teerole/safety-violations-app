package com.osd.safety.controller;

import com.osd.safety.dto.checklist.ChecklistDto;
import com.osd.safety.dto.checklist.ChecklistItemDto;
import com.osd.safety.dto.checklist.CreateChecklistRequest;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.ChecklistService;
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
 * Контроллер для работы с чек-листами
 */
@RestController
@RequestMapping("/api/checklists")
@RequiredArgsConstructor
@Tag(name = "Чек-листы", description = "API для работы с чек-листами безопасности")
public class ChecklistController {

    private final ChecklistService checklistService;

    @GetMapping("/templates")
    @Operation(summary = "Получить шаблоны чек-листов")
    public ResponseEntity<List<ChecklistDto>> getTemplates() {
        List<ChecklistDto> templates = checklistService.getTemplates();
        return ResponseEntity.ok(templates);
    }

    @GetMapping("/my")
    @Operation(summary = "Получить мои чек-листы")
    public ResponseEntity<Page<ChecklistDto>> getMyChecklists(
            @CurrentUser UserPrincipal currentUser,
            Pageable pageable) {
        Page<ChecklistDto> checklists = checklistService.getMyChecklists(currentUser.getId(), pageable);
        return ResponseEntity.ok(checklists);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить чек-лист по ID")
    public ResponseEntity<ChecklistDto> getChecklistById(@PathVariable Long id) {
        ChecklistDto checklist = checklistService.getChecklistById(id);
        return ResponseEntity.ok(checklist);
    }

    @PostMapping
    @Operation(summary = "Создать чек-лист")
    public ResponseEntity<ChecklistDto> createChecklist(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateChecklistRequest request) {
        ChecklistDto checklist = checklistService.createChecklist(currentUser.getId(), request);
        return new ResponseEntity<>(checklist, HttpStatus.CREATED);
    }

    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('SPECIALIST', 'ADMIN')")
    @Operation(summary = "Создать шаблон чек-листа")
    public ResponseEntity<ChecklistDto> createTemplate(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateChecklistRequest request) {
        request.setIsTemplate(true);
        ChecklistDto checklist = checklistService.createChecklist(currentUser.getId(), request);
        return new ResponseEntity<>(checklist, HttpStatus.CREATED);
    }

    @PostMapping("/from-template/{templateId}")
    @Operation(summary = "Создать чек-лист из шаблона")
    public ResponseEntity<ChecklistDto> createFromTemplate(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long templateId) {
        ChecklistDto checklist = checklistService.createFromTemplate(currentUser.getId(), templateId);
        return new ResponseEntity<>(checklist, HttpStatus.CREATED);
    }

    @PostMapping("/items/{itemId}/complete")
    @Operation(summary = "Отметить пункт выполненным")
    public ResponseEntity<ChecklistItemDto> completeItem(
            @CurrentUser UserPrincipal currentUser,
            @PathVariable Long itemId) {
        ChecklistItemDto item = checklistService.completeItem(itemId, currentUser.getId());
        return ResponseEntity.ok(item);
    }

    @PostMapping("/items/{itemId}/uncomplete")
    @Operation(summary = "Снять отметку выполнения")
    public ResponseEntity<ChecklistItemDto> uncompleteItem(@PathVariable Long itemId) {
        ChecklistItemDto item = checklistService.uncompleteItem(itemId);
        return ResponseEntity.ok(item);
    }

    @PutMapping("/items/{itemId}/comment")
    @Operation(summary = "Добавить комментарий к пункту чек-листа")
    public ResponseEntity<ChecklistItemDto> updateItemComment(
            @PathVariable Long itemId,
            @RequestBody java.util.Map<String, String> body) {
        String comment = body.get("comment");
        ChecklistItemDto item = checklistService.updateItemComment(itemId, comment);
        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить чек-лист")
    public ResponseEntity<Void> deleteChecklist(@PathVariable Long id) {
        checklistService.deleteChecklist(id);
        return ResponseEntity.noContent().build();
    }
}
