package com.osd.safety.dto.safety;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.osd.safety.entity.enums.SosStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO SOS-оповещения
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SosAlertDto {
    private Long id;
    private Long userId;
    private String userName;
    private String userPhone;
    
    /**
     * Alias for userName to match frontend expectations
     */
    @JsonProperty("userFullName")
    public String getUserFullName() {
        return userName;
    }
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String address;
    private SosStatus status;
    private String statusDisplayName;
    private String description;
    private Long responderId;
    private String responderName;
    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;
    private LocalDateTime resolvedAt;
}
