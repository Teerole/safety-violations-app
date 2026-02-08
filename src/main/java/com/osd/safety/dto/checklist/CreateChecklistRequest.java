package com.osd.safety.dto.checklist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO для создания чек-листа
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateChecklistRequest {

    @NotBlank(message = "Название обязательно")
    @Size(max = 255, message = "Название должно содержать не более 255 символов")
    private String title;

    private String description;

    private Boolean isTemplate = false;

    private List<String> items;
}
