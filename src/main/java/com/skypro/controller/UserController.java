package com.skypro.controller;

import com.skypro.dto.user.NewPasswordDTO;
import com.skypro.dto.user.UpdateUserDTO;
import com.skypro.dto.user.UserDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Пользователи", description = "API для управления пользователями")
@SecurityRequirement(name = "JWT")
public class UserController {

    @Operation(
            summary = "Получение текущего пользователя",
            description = "Возвращает информацию о текущем авторизованном пользователе"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser() {
        log.info("Getting current user");
        return ResponseEntity.ok(UserDTO.builder()
                .id(1L)
                .username("john_doe")
                .firstName("John")
                .lastName("Doe")
                .phone("+7 (999) 123-45-67")
                .email("john.doe@example.com")
                .avatarUrl("/avatars/1.jpg")
                .role("USER")
                .build());
    }

    @Operation(
            summary = "Обновление пользователя",
            description = "Обновляет данные текущего авторизованного пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь обновлен"),
            @ApiResponse(responseCode = "400", description = "Неверные данные"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping("/me")
    public ResponseEntity<UserDTO> updateCurrentUser(@Valid @RequestBody UpdateUserDTO updateUserDTO) {
        log.info("Updating current user: {}", updateUserDTO);
        return ResponseEntity.ok(UserDTO.builder()
                .id(1L)
                .username("john_doe")
                .firstName(updateUserDTO.getFirstName())
                .lastName(updateUserDTO.getLastName())
                .phone(updateUserDTO.getPhone())
                .email(updateUserDTO.getEmail())
                .avatarUrl("/avatars/1.jpg")
                .role("USER")
                .build());
    }

    @Operation(
            summary = "Смена пароля",
            description = "Изменяет пароль текущего авторизованного пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пароль изменен"),
            @ApiResponse(responseCode = "400", description = "Неверные данные"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping("/me/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody NewPasswordDTO newPasswordDTO) {
        log.info("Changing password");
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Обновление аватара пользователя",
            description = "Загружает новый аватар для текущего пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Аватар обновлен"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "400", description = "Неверный файл",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PatchMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> updateAvatar(
            @Parameter(description = "Файл аватара", required = true)
            @RequestParam("avatar") MultipartFile avatar) {
        log.info("Updating avatar, file size: {}", avatar.getSize());
        return ResponseEntity.ok("/avatars/1.jpg");
    }

    @Operation(
            summary = "Удаление аватара",
            description = "Удаляет аватар текущего пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Аватар удален"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping("/me/avatar")
    public ResponseEntity<Void> deleteAvatar() {
        log.info("Deleting avatar");
        return ResponseEntity.noContent().build();
    }
}