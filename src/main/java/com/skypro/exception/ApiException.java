package com.skypro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Базовое исключение для API.
 * <p>
 * Содержит HTTP статус и сообщение для ответа клиенту.
 * </p>
 */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public ApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}