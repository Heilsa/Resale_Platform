package com.skypro.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Обновление данных пользователя")
public class UpdateUserDTO {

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
}