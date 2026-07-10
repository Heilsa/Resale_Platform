package com.skypro.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на регистрацию пользователя")
public class RegisterDTO {

    @NotBlank(message = "Имя пользователя не может быть пустым")
    @Size(min = 4, max = 32, message = "Имя пользователя должно содержать от 4 до 32 символов")
    @Schema(description = "Имя пользователя", example = "john_doe", required = true)
    private String username;

    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 8, max = 255, message = "Пароль должен содержать от 8 до 255 символов")
    @Schema(description = "Пароль", example = "password123", required = true)
    private String password;

    @NotBlank(message = "Имя не может быть пустым")
    @Schema(description = "Имя пользователя", example = "John", required = true)
    private String firstName;

    @NotBlank(message = "Фамилия не может быть пустой")
    @Schema(description = "Фамилия пользователя", example = "Doe", required = true)
    private String lastName;

    @NotBlank(message = "Телефон не может быть пустым")
    @Pattern(regexp = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}",
            message = "Телефон должен быть в формате +7 (XXX) XXX-XX-XX")
    @Schema(description = "Номер телефона", example = "+7 (999) 123-45-67", required = true)
    private String phone;

    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Email должен быть корректным")
    @Schema(description = "Email пользователя", example = "john.doe@example.com", required = true)
    private String email;

    @Schema(description = "Роль пользователя", example = "USER", allowableValues = {"USER", "ADMIN"})
    private String role;
}