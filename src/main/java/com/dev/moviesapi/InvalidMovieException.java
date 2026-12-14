package com.dev.moviesapi;

import java.util.List;

/**
 * Thrown when a movie request fails domain validation.
 */
public class InvalidMovieException extends RuntimeException {
    private final List<String> errors;

    public InvalidMovieException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
