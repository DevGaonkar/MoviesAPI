package com.dev.moviesapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class MoviesapiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void fullMovieCrudAndSearchLifecycle() throws Exception {
        MovieRequest createRequest = new MovieRequest(
                "Parasite",
                "Bong Joon-ho",
                "Thriller",
                2019,
                new BigDecimal("8.5"));

        MvcResult createResult = mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Parasite"))
                .andReturn();

        MovieResponse created = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                MovieResponse.class);

        mockMvc.perform(get("/api/movies").param("genre", "thriller"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(created.id()));

        MovieRequest updateRequest = new MovieRequest(
                "Parasite",
                "Bong Joon-ho",
                "Drama",
                2019,
                new BigDecimal("8.6"));

        mockMvc.perform(put("/api/movies/{id}", created.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genre").value("Drama"))
                .andExpect(jsonPath("$.rating").value(8.6));

        MoviePatchRequest patchRequest = new MoviePatchRequest(null, null, null, null, new BigDecimal("9.0"));
        mockMvc.perform(patch("/api/movies/{id}", created.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(9.0));

        mockMvc.perform(delete("/api/movies/{id}", created.id()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/movies/{id}", created.id()))
                .andExpect(status().isNotFound());
    }
}
