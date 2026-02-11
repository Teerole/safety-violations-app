package com.osd.safety.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO запроса на регистрацию
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Имя обязательно")
    @Size(min = 1, max = 255, message = "Имя должно содержать от 1 до 255 символов")
    private String firstName;

    @NotBlank(message = "Фамилия обязательна")
    @Size(min = 1, max = 255, message = "Фамилия должна содержать от 1 до 255 символов")
    private String lastName;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный формат email")
    private String email;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, max = 100, message = "Пароль должен содержать от 6 до 100 символов")
    private String password;

    @Size(max = 50, message = "Телефон должен содержать не более 50 символов")
    private String phone;

    @Size(max = 50, message = "Роль должна содержать не более 50 символов")
    private String role;

    @Size(max = 255, message = "Должность должна содержать не более 255 символов")
    private String position;

    @Size(max = 255, message = "Специализация должна содержать не более 255 символов")
    private String specialization;

    @Size(max = 100, message = "Номер сертификата должен содержать не более 100 символов")
    private String certificateNumber;

    public String getFullName() {
        return (firstName != null ? firstName : "").trim() + " " + (lastName != null ? lastName : "").trim();
    }
}
