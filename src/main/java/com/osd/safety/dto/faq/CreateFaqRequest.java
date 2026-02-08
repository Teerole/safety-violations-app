package com.osd.safety.dto.faq;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для создания FAQ
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateFaqRequest {

    @NotBlank(message = "Вопрос обязателен")
    @Size(max = 500, message = "Вопрос должен содержать не более 500 символов")
    private String question;

    @NotBlank(message = "Ответ обязателен")
    private String answer;

    private Integer sortOrder = 0;

    private Boolean isActive = true;
}
