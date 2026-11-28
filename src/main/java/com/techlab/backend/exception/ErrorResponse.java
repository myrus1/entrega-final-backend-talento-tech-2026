package com.techlab.backend.exception;

import java.time.LocalDateTime;

/**
 * Formato único de respuesta para los errores de la API.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path) {
}
