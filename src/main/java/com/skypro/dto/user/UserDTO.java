package com.skypro.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Данные пользователя")
public class UserDTO {

    @Schema(description = "ID пользователя", example = "1")
    private Long id;

    @Schema(description = "Имя пользователя", example = "john_doe")
    private String username;

    @Schema(description = "Имя", example = "John")
    private String firstName;

    @Schema(description = "Фамилия", example = "Doe")
    private String lastName;

    @Schema(description = "Телефон", example = "+7 (999) 123-45-67")
    private String phone;

    @Schema(description = "Email", example = "john.doe@example.com")
    private String email;

    @Schema(description = "URL аватара", example = "/images/avatars/123.jpg")
    private String avatarUrl;

    @Schema(description = "Роль пользователя", example = "USER")
    private String role;
}
