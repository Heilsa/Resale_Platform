package com.skypro.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Глобальный обработчик исключений.
 * <p>
 * Перехватывает все исключения, возникающие в приложении,
 * и возвращает клиенту структурированные ответы с соответствующими HTTP статусами.
 * </p>
 *
 * @author Artem
 * @version 1.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обрабатывает исключение ApiException.
     *
     * @param ex исключение ApiException
     * @return ответ с соответствующим HTTP статусом из исключения
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
        log.error("API exception: {}", ex.getMessage());
        return ResponseEntity.status(ex.getStatus())
                .body(new ErrorResponse(ex.getStatus().value(), ex.getMessage(), LocalDateTime.now()));
    }

    /**
     * Обрабатывает исключение, когда запрашиваемый ресурс не найден.
     *
     * @param ex исключение NotFoundException
     * @return ответ с HTTP статусом 404 Not Found
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex) {
        log.error("Not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(404, ex.getMessage(), LocalDateTime.now()));
    }

    /**
     * Обрабатывает исключение при недостатке прав доступа.
     *
     * @param ex исключение ForbiddenException
     * @return ответ с HTTP статусом 403 Forbidden
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException ex) {
        log.error("Forbidden: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse(403, ex.getMessage(), LocalDateTime.now()));
    }

    /**
     * Обрабатывает ошибки аутентификации (неверные учетные данные).
     *
     * @param ex исключение BadCredentialsException
     * @return ответ с HTTP статусом 401 Unauthorized
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        log.error("Bad credentials: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(401, "Invalid username or password", LocalDateTime.now()));
    }

    /**
     * Обрабатывает ошибки доступа (недостаточно прав).
     *
     * @param ex исключение AccessDeniedException
     * @return ответ с HTTP статусом 403 Forbidden
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        log.error("Access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse(403, "Access denied", LocalDateTime.now()));
    }

    /**
     * Обрабатывает ошибки валидации DTO.
     *
     * @param ex исключение MethodArgumentNotValidException
     * @return ответ с HTTP статусом 400 Bad Request и списком ошибок
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        log.error("Validation failed: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ValidationErrorResponse(400, "Validation failed", errors));
    }

    /**
     * Обрабатывает IllegalArgumentException.
     *
     * @param ex исключение IllegalArgumentException
     * @return ответ с HTTP статусом 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        log.error("Illegal argument: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(400, ex.getMessage(), LocalDateTime.now()));
    }

    /**
     * Обрабатывает RuntimeException.
     *
     * @param ex исключение RuntimeException
     * @return ответ с HTTP статусом 400 Bad Request
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime exception: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(400, ex.getMessage(), LocalDateTime.now()));
    }

    /**
     * Обрабатывает все остальные исключения (как запасной вариант).
     *
     * @param ex исключение Exception
     * @return ответ с HTTP статусом 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(500, "Internal server error", LocalDateTime.now()));
    }

    /**
     * Класс для стандартного ответа с ошибкой.
     *
     * @param status    HTTP статус
     * @param message   сообщение об ошибке
     * @param timestamp время возникновения ошибки
     */
    public record ErrorResponse(int status, String message, LocalDateTime timestamp) {}

    /**
     * Класс для ответа с ошибками валидации.
     *
     * @param status  HTTP статус
     * @param message общее сообщение
     * @param errors  список ошибок по полям
     */
    public record ValidationErrorResponse(int status, String message, Map<String, String> errors) {}
}