package com.motoshop.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cau truc phan hoi loi chuan JSON cho RESTful API.
 */
public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        String traceId,
        Map<String, String> fieldErrors
) {
    public ApiErrorResponse(int status, String error, String message, String path) {
        this(LocalDateTime.now(), status, error, message, path, null, null);
    }

    public ApiErrorResponse(int status, String error, String message, String path, String traceId) {
        this(LocalDateTime.now(), status, error, message, path, traceId, null);
    }
}
