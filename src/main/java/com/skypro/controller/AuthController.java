package com.skypro.controller;

import com.skypro.dto.auth.LoginDTO;
import com.skypro.dto.auth.RegisterDTO;
import com.skypro.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер для аутентификации и регистрации пользователей.
 * <p>
 * Предоставляет REST API для входа в систему и создания новых аккаунтов.
 * Эндпоинты этого контроллера доступны без авторизации.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Аутентификация", description = "API для аутентификации и регистрации пользователей")
public class AuthController {

    private final AuthService authService;

    /**
     * Выполняет вход пользователя в систему.
     * <p>
     * При успешной аутентификации возвращает JWT токен,
     * который необходимо использовать для авторизации в защищённых эндпоинтах.
     * </p>
     *
     * @param loginDTO данные для входа (имя пользователя, пароль)
     * @return JWT токен в теле ответа
     */
    @Operation(
            summary = "Вход в систему",
            description = "Аутентификация пользователя по имени пользователя и паролю"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный вход"),
            @ApiResponse(responseCode = "401", description = "Неверные учетные данные",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("Login request for user: {}", loginDTO.getUsername());
        String token = authService.login(loginDTO);
        return ResponseEntity.ok(token);
    }

    /**
     * Регистрирует нового пользователя.
     * <p>
     * Создаёт нового пользователя с ролью USER.
     * Проверяет уникальность имени пользователя и email.
     * </p>
     *
     * @param registerDTO данные для регистрации
     * @return статус 201 Created при успешной регистрации
     */
    @Operation(
            summary = "Регистрация",
            description = "Регистрация нового пользователя в системе"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь зарегистрирован"),
            @ApiResponse(responseCode = "400", description = "Неверные данные"),
            @ApiResponse(responseCode = "409", description = "Пользователь уже существует",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        log.info("Register request for user: {}", registerDTO.getUsername());
        authService.register(registerDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}