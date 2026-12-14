package com.dev.moviesapi;

import java.math.BigDecimal;

/**
 * Request payload for creating or fully replacing a movie.
 */
public record MovieRequest(
        String title,
        String director,
        String genre,
        Integer releaseYear,
        BigDecimal rating) {
}
