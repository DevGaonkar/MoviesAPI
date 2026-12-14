package com.dev.moviesapi;

import java.math.BigDecimal;

/**
 * Request payload for partially updating a movie; null fields are left unchanged.
 */
public record MoviePatchRequest(
        String title,
        String director,
        String genre,
        Integer releaseYear,
        BigDecimal rating) {
}
