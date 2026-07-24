package com.skypro.exception;

import org.springframework.http.HttpStatus;

/**
 * Исключение, выбрасываемое при отсутствии запрашиваемого ресурса.
 * <p>
 * Возвращает HTTP статус 404 Not Found.
 * </p>
 */
public class NotFoundException extends ApiException {

    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }

    public NotFoundException(String entityName, Long id) {
        super(HttpStatus.NOT_FOUND, entityName + " with id " + id + " not found");
    }
}