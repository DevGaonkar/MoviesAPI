package com.dev.moviesapi;

import java.time.Instant;
import java.util.List;

/**
 * Standardized JSON error payload returned by the API.
 */
public record ApiError(
        int status,
        String error,
        String message,
        List<String> details,
        Instant timestamp) {

    public static ApiError of(int status, String error, String message, List<String> details) {
        return new ApiError(status, error, message, details, Instant.now());
    }
}
