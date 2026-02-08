package com.osd.safety.dto.violation;

import com.osd.safety.entity.enums.ViolationSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO для создания нарушения
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateViolationRequest {

    private Long categoryId;

    @NotBlank(message = "Заголовок обязателен")
    @Size(max = 255, message = "Заголовок должен содержать не более 255 символов")
    private String title;

    private String description;

    private ViolationSeverity severity = ViolationSeverity.MEDIUM;

    @Size(max = 500, message = "Местоположение должно содержать не более 500 символов")
    private String location;

    private BigDecimal latitude;

    private BigDecimal longitude;

    @Size(max = 500, message = "URL изображения должен содержать не более 500 символов")
    private String imageUrl;

    private LocalDateTime incidentDate;
}
