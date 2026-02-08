package com.osd.safety.dto.safety;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO для отправки геолокации
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendLocationRequest {

    @NotNull(message = "Широта обязательна")
    private BigDecimal latitude;

    @NotNull(message = "Долгота обязательна")
    private BigDecimal longitude;

    private String address;

    private BigDecimal accuracy;
}
