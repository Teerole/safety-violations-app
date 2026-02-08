package com.osd.safety.dto.reference;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для создания справочной информации
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReferenceInfoRequest {

    @NotBlank(message = "Заголовок обязателен")
    @Size(max = 255, message = "Заголовок должен содержать не более 255 символов")
    private String title;

    @NotBlank(message = "Содержание обязательно")
    private String content;

    @Size(max = 100, message = "Категория должна содержать не более 100 символов")
    private String category;

    @Size(max = 500, message = "URL документа должен содержать не более 500 символов")
    private String documentUrl;
}
