package com.osd.safety.dto.checklist;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO пункта чек-листа
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChecklistItemDto {
    private Long id;
    private String itemText;
    private String description;
    private String comment;
    private Boolean isCompleted;
    private Integer sortOrder;
    private LocalDateTime completedAt;
    private Long completedById;
    private String completedByName;
}
