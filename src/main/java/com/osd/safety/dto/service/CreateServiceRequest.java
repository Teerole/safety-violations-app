package com.osd.safety.dto.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO для создания услуги
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateServiceRequest {

    @NotBlank(message = "Название обязательно")
    @Size(max = 255, message = "Название должно содержать не более 255 символов")
    private String title;

    private String description;

    @PositiveOrZero(message = "Цена должна быть положительной или нулевой")
    private BigDecimal price;

    private Boolean isActive = true;
}
