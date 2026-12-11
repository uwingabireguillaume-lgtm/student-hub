package com.unilak.student_hub.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** Consistent error body returned for every failed request. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
