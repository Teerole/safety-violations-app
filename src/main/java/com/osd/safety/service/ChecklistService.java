package com.osd.safety.service;

import com.osd.safety.dto.checklist.ChecklistDto;
import com.osd.safety.dto.checklist.ChecklistItemDto;
import com.osd.safety.dto.checklist.CreateChecklistRequest;
import com.osd.safety.entity.Checklist;
import com.osd.safety.entity.ChecklistItem;
import com.osd.safety.entity.User;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.ChecklistItemRepository;
import com.osd.safety.repository.ChecklistRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Сервис для работы с чек-листами
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChecklistService {

    private final ChecklistRepository checklistRepository;
    private final ChecklistItemRepository itemRepository;
    private final UserRepository userRepository;

    public List<ChecklistDto> getTemplates() {
        return checklistRepository.findByIsTemplateTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Page<ChecklistDto> getMyChecklists(Long userId, Pageable pageable) {
        return checklistRepository.findByCreatedByIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::mapToDto);
    }

    public ChecklistDto getChecklistById(Long id) {
        Checklist checklist = checklistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Чек-лист", "id", id));
        return mapToDto(checklist);
    }

    @Transactional
    public ChecklistDto createChecklist(Long userId, CreateChecklistRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        Checklist checklist = Checklist.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .createdBy(user)
                .isTemplate(request.getIsTemplate() != null ? request.getIsTemplate() : false)
                .build();

        checklist = checklistRepository.save(checklist);

        // Добавляем пункты
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (int i = 0; i < request.getItems().size(); i++) {
                ChecklistItem item = ChecklistItem.builder()
                        .checklist(checklist)
                        .itemText(request.getItems().get(i))
                        .sortOrder(i)
                        .isCompleted(false)
                        .build();
                itemRepository.save(item);
                checklist.getItems().add(item);
            }
        }

        log.info("Создан чек-лист: {} пользователем {}", checklist.getTitle(), user.getEmail());
        return mapToDto(checklist);
    }

    @Transactional
    public ChecklistDto createFromTemplate(Long userId, Long templateId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        Checklist template = checklistRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Шаблон", "id", templateId));

        // Создаем копию чек-листа
        Checklist checklist = Checklist.builder()
                .title(template.getTitle())
                .description(template.getDescription())
                .createdBy(user)
                .isTemplate(false)
                .build();

        checklist = checklistRepository.save(checklist);

        // Копируем пункты
        List<ChecklistItem> templateItems = itemRepository.findByChecklistIdOrderBySortOrderAsc(templateId);
        for (ChecklistItem templateItem : templateItems) {
            ChecklistItem item = ChecklistItem.builder()
                    .checklist(checklist)
                    .itemText(templateItem.getItemText())
                    .description(templateItem.getDescription())
                    .sortOrder(templateItem.getSortOrder())
                    .isCompleted(false)
                    .build();
            itemRepository.save(item);
            checklist.getItems().add(item);
        }

        log.info("Создан чек-лист из шаблона: {} пользователем {}", checklist.getTitle(), user.getEmail());
        return mapToDto(checklist);
    }

    @Transactional
    public ChecklistItemDto completeItem(Long itemId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", userId));

        ChecklistItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Пункт чек-листа", "id", itemId));

        item.complete(user);
        item = itemRepository.save(item);

        log.info("Пункт чек-листа #{} выполнен пользователем {}", itemId, user.getEmail());
        return mapItemToDto(item);
    }

    @Transactional
    public ChecklistItemDto uncompleteItem(Long itemId) {
        ChecklistItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Пункт чек-листа", "id", itemId));

        item.uncomplete();
        item = itemRepository.save(item);

        log.info("Пункт чек-листа #{} снят с выполнения", itemId);
        return mapItemToDto(item);
    }

    @Transactional
    public void deleteChecklist(Long id) {
        Checklist checklist = checklistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Чек-лист", "id", id));
        
        checklistRepository.delete(checklist);
        log.info("Удален чек-лист: {}", checklist.getTitle());
    }

    private ChecklistDto mapToDto(Checklist checklist) {
        List<ChecklistItemDto> items = checklist.getItems().stream()
                .map(this::mapItemToDto)
                .collect(Collectors.toList());

        int completed = (int) checklist.getItems().stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsCompleted()))
                .count();

        return ChecklistDto.builder()
                .id(checklist.getId())
                .title(checklist.getTitle())
                .description(checklist.getDescription())
                .createdById(checklist.getCreatedBy() != null ? checklist.getCreatedBy().getId() : null)
                .createdByName(checklist.getCreatedBy() != null ? checklist.getCreatedBy().getFullName() : null)
                .isTemplate(checklist.getIsTemplate())
                .createdAt(checklist.getCreatedAt())
                .items(items)
                .totalItems(items.size())
                .completedItems(completed)
                .build();
    }

    @Transactional
    public ChecklistItemDto updateItemComment(Long itemId, String comment) {
        ChecklistItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Пункт чек-листа", "id", itemId));
        item.setComment(comment);
        item = itemRepository.save(item);
        return mapItemToDto(item);
    }

    private ChecklistItemDto mapItemToDto(ChecklistItem item) {
        return ChecklistItemDto.builder()
                .id(item.getId())
                .itemText(item.getItemText())
                .description(item.getDescription())
                .comment(item.getComment())
                .isCompleted(item.getIsCompleted())
                .sortOrder(item.getSortOrder())
                .completedAt(item.getCompletedAt())
                .completedById(item.getCompletedBy() != null ? item.getCompletedBy().getId() : null)
                .completedByName(item.getCompletedBy() != null ? item.getCompletedBy().getFullName() : null)
                .build();
    }
}
