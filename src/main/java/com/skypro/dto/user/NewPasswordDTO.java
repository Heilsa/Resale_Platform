package com.skypro.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запрос на смену пароля")
public class NewPasswordDTO {

    @NotBlank(message = "Текущий пароль не может быть пустым")
    @Schema(description = "Текущий пароль", example = "oldPassword123", required = true)
    private String currentPassword;

    @NotBlank(message = "Новый пароль не может быть пустым")
    @Size(min = 8, max = 255, message = "Новый пароль должен содержать от 8 до 255 символов")
    @Schema(description = "Новый пароль", example = "newPassword123", required = true)
    private String newPassword;
}