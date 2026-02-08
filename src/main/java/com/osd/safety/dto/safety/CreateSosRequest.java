package com.osd.safety.dto.safety;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO для создания SOS-сигнала
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSosRequest {

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String address;

    private String description;
}
