package com.osd.safety.dto.violation;

import com.osd.safety.entity.enums.ViolationSeverity;
import com.osd.safety.entity.enums.ViolationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO нарушения
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ViolationDto {
    private Long id;
    private Long reporterId;
    private String reporterName;
    private Long categoryId;
    private String categoryName;
    private String categoryColor;
    private String title;
    private String description;
    private ViolationSeverity severity;
    private String severityDisplayName;
    private ViolationStatus status;
    private String statusDisplayName;
    private String location;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String imageUrl;
    private LocalDateTime incidentDate;
    private LocalDateTime createdAt;
}
