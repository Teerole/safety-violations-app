package com.osd.safety.dto.safety;

import com.osd.safety.entity.enums.TimerStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO таймера задачи
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskTimerDto {
    private Long id;
    private Long userId;
    private String userName;
    private String taskName;
    private String description;
    private Integer durationMinutes;
    private TimerStatus status;
    private String statusDisplayName;
    private LocalDateTime startedAt;
    private LocalDateTime expectedEndAt;
    private LocalDateTime confirmedAt;
    private boolean isOverdue;
}
