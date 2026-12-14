package com.dev.moviesapi;

import java.math.BigDecimal;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic and validation for managing movies.
 */
@Service
@Transactional(readOnly = true)
public class MovieService {

    private static final int MIN_RELEASE_YEAR = 1888;
    private static final BigDecimal MAX_RATING = new BigDecimal("10.0");

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    /**
     * Returns all movies matching the optional filter criteria, ordered by ID.
     */
    public List<MovieResponse> getMovies(String title, String genre, String director, Integer releaseYear) {
        Specification<Movie> spec = buildFilterSpec(title, genre, director, releaseYear);
        return movieRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(MovieResponse::from)
                .toList();
    }

    /**
     * Returns a single movie by ID or throws {@link MovieNotFoundException}.
     */
    public MovieResponse getMovieById(Long id) {
        return MovieResponse.from(findMovieOrThrow(id));
    }

    /**
     * Validates and persists a new movie.
     */
    @Transactional
    public MovieResponse createMovie(MovieRequest request) {
        if (request == null) {
            throw new InvalidMovieException(List.of("Request body must not be null"));
        }
        Movie movie = new Movie();
        applyAndValidate(
                movie,
                request.title(),
                request.director(),
                request.genre(),
                request.releaseYear(),
                request.rating());
        return MovieResponse.from(movieRepository.save(movie));
    }

    /**
     * Validates and replaces all fields of an existing movie.
     */
    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {
        if (request == null) {
            throw new InvalidMovieException(List.of("Request body must not be null"));
        }
        Movie movie = findMovieOrThrow(id);
        applyAndValidate(
                movie,
                request.title(),
                request.director(),
                request.genre(),
                request.releaseYear(),
                request.rating());
        return MovieResponse.from(movieRepository.save(movie));
    }

    /**
     * Applies non-null fields from a patch request and validates the resulting movie state.
     */
    @Transactional
    public MovieResponse patchMovie(Long id, MoviePatchRequest request) {
        if (request == null) {
            throw new InvalidMovieException(List.of("Request body must not be null"));
        }
        Movie movie = findMovieOrThrow(id);
        applyAndValidate(
                movie,
                request.title() != null ? request.title() : movie.getTitle(),
                request.director() != null ? request.director() : movie.getDirector(),
                request.genre() != null ? request.genre() : movie.getGenre(),
                request.releaseYear() != null ? request.releaseYear() : movie.getReleaseYear(),
                request.rating() != null ? request.rating() : movie.getRating());
        return MovieResponse.from(movieRepository.save(movie));
    }

    /**
     * Deletes an existing movie by ID or throws {@link MovieNotFoundException}.
     */
    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = findMovieOrThrow(id);
        movieRepository.delete(movie);
    }

    private Movie findMovieOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    private static Specification<Movie> buildFilterSpec(
            String title, String genre, String director, Integer releaseYear) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (hasText(title)) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.trim().toLowerCase() + "%"));
            }
            if (hasText(genre)) {
                predicates.add(cb.equal(cb.lower(root.get("genre")), genre.trim().toLowerCase()));
            }
            if (hasText(director)) {
                predicates.add(cb.like(cb.lower(root.get("director")), "%" + director.trim().toLowerCase() + "%"));
            }
            if (releaseYear != null) {
                predicates.add(cb.equal(root.get("releaseYear"), releaseYear));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static void applyAndValidate(
            Movie movie,
            String title,
            String director,
            String genre,
            Integer releaseYear,
            BigDecimal rating) {
        List<String> errors = new ArrayList<>();
        if (!hasText(title)) {
            errors.add("title is required");
        }
        if (!hasText(director)) {
            errors.add("director is required");
        }
        if (!hasText(genre)) {
            errors.add("genre is required");
        }
        int maxReleaseYear = Year.now().getValue() + 5;
        if (releaseYear == null) {
            errors.add("releaseYear is required");
        } else if (releaseYear < MIN_RELEASE_YEAR || releaseYear > maxReleaseYear) {
            errors.add("releaseYear must be between " + MIN_RELEASE_YEAR + " and " + maxReleaseYear);
        }
        if (rating != null && (rating.compareTo(BigDecimal.ZERO) < 0 || rating.compareTo(MAX_RATING) > 0)) {
            errors.add("rating must be between 0.0 and 10.0");
        }
        if (!errors.isEmpty()) {
            throw new InvalidMovieException(errors);
        }

        movie.setTitle(title.trim());
        movie.setDirector(director.trim());
        movie.setGenre(genre.trim());
        movie.setReleaseYear(releaseYear);
        movie.setRating(rating);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
