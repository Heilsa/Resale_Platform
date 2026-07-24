package com.skypro.exception;

import org.springframework.http.HttpStatus;

/**
 * Исключение, выбрасываемое при недостатке прав доступа.
 * <p>
 * Возвращает HTTP статус 403 Forbidden.
 * </p>
 */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}