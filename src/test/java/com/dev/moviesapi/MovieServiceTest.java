package com.dev.moviesapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void createMovieTrimsFieldsAndPersists() {
        MovieRequest request = new MovieRequest(
                "  Inception  ",
                "  Christopher Nolan ",
                " Sci-Fi ",
                2010,
                new BigDecimal("8.8"));

        when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> {
            Movie saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        MovieResponse response = movieService.createMovie(request);

        assertEquals(1L, response.id());
        assertEquals("Inception", response.title());
        assertEquals("Christopher Nolan", response.director());
        assertEquals("Sci-Fi", response.genre());
        assertEquals(2010, response.releaseYear());
        assertEquals(new BigDecimal("8.8"), response.rating());
    }

    @Test
    void createMovieRejectsInvalidFields() {
        MovieRequest request = new MovieRequest(" ", "", null, 1800, new BigDecimal("10.5"));

        InvalidMovieException ex = assertThrows(
                InvalidMovieException.class,
                () -> movieService.createMovie(request));

        assertEquals(5, ex.getErrors().size());
        assertTrue(ex.getMessage().contains("title is required"));
        assertTrue(ex.getMessage().contains("rating must be between 0.0 and 10.0"));
    }

    @Test
    void getMovieByIdThrowsWhenMissing() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        MovieNotFoundException ex = assertThrows(
                MovieNotFoundException.class,
                () -> movieService.getMovieById(99L));

        assertEquals("Movie not found with id: 99", ex.getMessage());
    }

    @Test
    void patchMovieUpdatesProvidedFieldsOnly() {
        Movie existing = new Movie("Dune", "Denis Villeneuve", "Sci-Fi", 2021, new BigDecimal("8.0"));
        existing.setId(4L);

        when(movieRepository.findById(4L)).thenReturn(Optional.of(existing));
        when(movieRepository.save(any(Movie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MoviePatchRequest patch = new MoviePatchRequest(null, null, null, null, new BigDecimal("8.2"));
        MovieResponse updated = movieService.patchMovie(4L, patch);

        assertEquals("Dune", updated.title());
        assertEquals("Denis Villeneuve", updated.director());
        assertEquals("Sci-Fi", updated.genre());
        assertEquals(2021, updated.releaseYear());
        assertEquals(new BigDecimal("8.2"), updated.rating());
    }

    @Test
    void deleteMovieDeletesExistingEntity() {
        Movie existing = new Movie("Arrival", "Denis Villeneuve", "Sci-Fi", 2016, new BigDecimal("7.9"));
        existing.setId(7L);

        when(movieRepository.findById(7L)).thenReturn(Optional.of(existing));

        movieService.deleteMovie(7L);

        verify(movieRepository).delete(existing);
    }
}
