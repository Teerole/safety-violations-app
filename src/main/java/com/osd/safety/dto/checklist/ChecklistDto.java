package com.osd.safety.dto.checklist;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO чек-листа
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChecklistDto {
    private Long id;
    private String title;
    private String description;
    private Long createdById;
    private String createdByName;
    private Boolean isTemplate;
    private LocalDateTime createdAt;
    private List<ChecklistItemDto> items;
    private int totalItems;
    private int completedItems;
}
