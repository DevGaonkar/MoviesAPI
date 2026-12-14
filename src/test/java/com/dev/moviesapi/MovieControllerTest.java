package com.dev.moviesapi;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MovieService movieService;

    @Test
    void getMoviesPassesQueryFilters() throws Exception {
        MovieResponse movie = new MovieResponse(1L, "Inception", "Christopher Nolan", "Sci-Fi", 2010, new BigDecimal("8.8"));
        when(movieService.getMovies(null, "Sci-Fi", null, 2010)).thenReturn(List.of(movie));

        mockMvc.perform(get("/api/movies")
                        .param("genre", "Sci-Fi")
                        .param("releaseYear", "2010"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    void getMovieByIdReturnsNotFoundWhenMissing() throws Exception {
        when(movieService.getMovieById(42L)).thenThrow(new MovieNotFoundException(42L));

        mockMvc.perform(get("/api/movies/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Movie not found with id: 42"));
    }

    @Test
    void createMovieReturnsCreatedWithLocationHeader() throws Exception {
        MovieRequest request = new MovieRequest("Interstellar", "Christopher Nolan", "Sci-Fi", 2014, new BigDecimal("8.7"));
        MovieResponse response = new MovieResponse(10L, "Interstellar", "Christopher Nolan", "Sci-Fi", 2014, new BigDecimal("8.7"));
        when(movieService.createMovie(any(MovieRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/movies/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Interstellar"));
    }

    @Test
    void createMovieReturnsBadRequestOnValidationFailure() throws Exception {
        MovieRequest invalid = new MovieRequest("", "Nolan", "Sci-Fi", 2014, new BigDecimal("8.7"));
        when(movieService.createMovie(any(MovieRequest.class)))
                .thenThrow(new InvalidMovieException(List.of("title is required")));

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details[0]").value("title is required"));
    }

    @Test
    void createMovieReturnsBadRequestOnMalformedJson() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed or missing JSON request body"));
    }

    @Test
    void updateAndPatchAndDeleteMovieSucceed() throws Exception {
        MovieRequest putRequest = new MovieRequest("Dune", "Denis Villeneuve", "Sci-Fi", 2021, new BigDecimal("8.0"));
        MovieResponse putResponse = new MovieResponse(3L, "Dune", "Denis Villeneuve", "Sci-Fi", 2021, new BigDecimal("8.0"));
        when(movieService.updateMovie(eq(3L), any(MovieRequest.class))).thenReturn(putResponse);

        mockMvc.perform(put("/api/movies/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(putRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"));

        MoviePatchRequest patchRequest = new MoviePatchRequest(null, null, null, null, new BigDecimal("8.5"));
        MovieResponse patchResponse = new MovieResponse(3L, "Dune", "Denis Villeneuve", "Sci-Fi", 2021, new BigDecimal("8.5"));
        when(movieService.patchMovie(eq(3L), any(MoviePatchRequest.class))).thenReturn(patchResponse);

        mockMvc.perform(patch("/api/movies/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(8.5));

        doNothing().when(movieService).deleteMovie(3L);

        mockMvc.perform(delete("/api/movies/3"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getMovieWithNonNumericIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/movies/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
