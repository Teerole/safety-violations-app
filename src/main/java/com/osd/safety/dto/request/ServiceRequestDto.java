package com.osd.safety.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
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
    
    /**
     * Alias for userName to match frontend expectations
     */
    @JsonProperty("userFullName")
    public String getUserFullName() {
        return userName;
    }
    
    /**
     * Alias for serviceTitle to match frontend expectations
     */
    @JsonProperty("serviceName")
    public String getServiceName() {
        return serviceTitle;
    }
}
