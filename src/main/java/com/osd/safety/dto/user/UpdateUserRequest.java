package com.osd.safety.dto.user;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для обновления профиля пользователя
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {

    @Size(min = 2, max = 255, message = "ФИО должно содержать от 2 до 255 символов")
    private String fullName;

    @Size(max = 50, message = "Телефон должен содержать не более 50 символов")
    private String phone;

    @Size(max = 500, message = "URL аватара должен содержать не более 500 символов")
    private String avatarUrl;

    private Boolean isTrackingEnabled;
}
