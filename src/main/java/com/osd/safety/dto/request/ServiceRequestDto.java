package com.osd.safety.dto.request;

import com.osd.safety.entity.enums.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO заявки на услугу
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequestDto {
    private Long id;
    private Long userId;
    private String userName;
    private Long specialistId;
    private String specialistName;
    private Long serviceId;
    private String serviceTitle;
    private RequestStatus status;
    private String statusDisplayName;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
