package com.osd.safety.dto.news;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для создания новости
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateNewsRequest {

    @NotBlank(message = "Заголовок обязателен")
    @Size(max = 255, message = "Заголовок должен содержать не более 255 символов")
    private String title;

    @NotBlank(message = "Содержание обязательно")
    private String content;

    @Size(max = 500, message = "URL изображения должен содержать не более 500 символов")
    private String imageUrl;

    private Boolean isPublished = false;
}
