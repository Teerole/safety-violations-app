package com.osd.safety.dto.safety;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для создания таймера задачи
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTimerRequest {

    @NotBlank(message = "Название задачи обязательно")
    @Size(max = 255, message = "Название должно содержать не более 255 символов")
    private String taskName;

    private String description;

    @NotNull(message = "Продолжительность обязательна")
    @Positive(message = "Продолжительность должна быть положительной")
    private Integer durationMinutes;
}
