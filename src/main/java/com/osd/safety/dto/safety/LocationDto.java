package com.osd.safety.dto.safety;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO геолокации
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationDto {
    private Long id;
    private Long userId;
    private String userName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String address;
    private BigDecimal accuracy;
    private LocalDateTime recordedAt;
    private Boolean hasSos;
    
    /**
     * Alias for userName to match frontend expectations
     */
    @JsonProperty("userFullName")
    public String getUserFullName() {
        return userName;
    }
    
    /**
     * Alias for recordedAt to match frontend expectations
     */
    @JsonProperty("timestamp")
    public LocalDateTime getTimestamp() {
        return recordedAt;
    }
}
