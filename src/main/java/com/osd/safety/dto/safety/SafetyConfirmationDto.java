package com.osd.safety.dto.safety;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO подтверждения безопасности
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SafetyConfirmationDto {
    private Long id;
    private Long userId;
    private String userName;
    private Long timerId;
    private String timerTaskName;
    private String confirmationType;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String notes;
    private LocalDateTime confirmedAt;
}
