package com.hnk24cntt3dangkhanhan_004.controller;

import com.hnk24cntt3dangkhanhan_004.dto.MoviePatchRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieRequest;
import com.hnk24cntt3dangkhanhan_004.dto.MovieResponse;
import com.hnk24cntt3dangkhanhan_004.entity.Genre;
import com.hnk24cntt3dangkhanhan_004.exception.GlobalExceptionHandler;
import com.hnk24cntt3dangkhanhan_004.exception.MovieNotFoundException;
import com.hnk24cntt3dangkhanhan_004.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
@Import(GlobalExceptionHandler.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MovieService movieService;

    @Test
    void getMovies_returnsPagedMovies() throws Exception {
        MovieResponse movie = new MovieResponse(1L, "The Matrix", "Wachowskis", 136, Genre.ACTION, false);
        when(movieService.getMovies(eq("matrix"), eq("ACTION"), any()))
                .thenReturn(new PageImpl<>(List.of(movie), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/movies")
                        .param("keyword", "matrix")
                        .param("genre", "ACTION")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("The Matrix"));
    }

    @Test
    void createMovie_validRequest_returnsCreated() throws Exception {
        MovieRequest request = new MovieRequest("Inception", "Christopher Nolan", 148, "SCIENCE_FICTION");
        MovieResponse response = new MovieResponse(1L, "Inception", "Christopher Nolan", 148, Genre.SCIENCE_FICTION, false);
        when(movieService.createMovie(request)).thenReturn(response);

        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/movies/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.genre").value("SCIENCE_FICTION"));
    }

    @Test
    void createMovie_invalidRequest_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Title is required"))
                .andExpect(jsonPath("$.director").value("Director is required"))
                .andExpect(jsonPath("$.durationMinutes").value("Duration minutes is required"))
                .andExpect(jsonPath("$.genre").value("Genre is required"));
    }

    @Test
    void updateMovie_notFound_returnsNotFound() throws Exception {
        MovieRequest request = new MovieRequest("Missing", "Unknown", 100, "ACTION");
        when(movieService.updateMovie(99L, request)).thenThrow(new MovieNotFoundException(99L));

        mockMvc.perform(put("/api/movies/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie not found with id: 99"));
    }

    @Test
    void patchMovie_validRequest_returnsOk() throws Exception {
        MoviePatchRequest request = new MoviePatchRequest(null, "James Cameron", 162, null);
        MovieResponse response = new MovieResponse(1L, "Avatar", "James Cameron", 162, Genre.SCIENCE_FICTION, false);
        when(movieService.patchMovie(1L, request)).thenReturn(response);

        mockMvc.perform(patch("/api/movies/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.director").value("James Cameron"))
                .andExpect(jsonPath("$.durationMinutes").value(162));
    }

    @Test
    void deleteMovie_notFound_returnsNotFound() throws Exception {
        doThrow(new MovieNotFoundException(99L)).when(movieService).deleteMovie(99L);

        mockMvc.perform(delete("/api/movies/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie not found with id: 99"));
    }
}
