package com.dev.moviesapi;

import java.math.BigDecimal;

/**
 * Response payload representing a persisted movie.
 */
public record MovieResponse(
        Long id,
        String title,
        String director,
        String genre,
        Integer releaseYear,
        BigDecimal rating) {

    public static MovieResponse from(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getGenre(),
                movie.getReleaseYear(),
                movie.getRating());
    }
}
