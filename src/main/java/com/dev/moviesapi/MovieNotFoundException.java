package com.dev.moviesapi;

/**
 * Thrown when a requested movie cannot be found.
 */
public class MovieNotFoundException extends RuntimeException {
    public MovieNotFoundException(Long id) {
        super("Movie not found with id: " + id);
    }
}
