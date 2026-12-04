package com.example.inventory_ms_api.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
        Integer status,
        String message,
        String path,
        LocalDateTime timestamp
) {
}
