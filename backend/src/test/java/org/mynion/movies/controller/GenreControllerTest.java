package org.mynion.movies.controller;

import org.junit.jupiter.api.Test;
import org.mynion.movies.dto.tmdb.GenreDto;
import org.mynion.movies.dto.tmdb.GenresDto;
import org.mynion.movies.service.TmdbService;
import org.mynion.movies.util.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GenreController.class)
class GenreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TmdbService tmdbService;

    @Test
    void shouldReturnMovieGenres() throws Exception {
        // Arrange
        GenresDto genresDto = new GenresDto(List.of(
                new GenreDto(28L, "Action"),
                new GenreDto(18L, "Drama")
        ));

        when(tmdbService.getGenres(MediaType.MOVIE))
                .thenReturn(genresDto);

        // Act & Assert
        mockMvc.perform(get("/api/genres")
                        .param("type", "MOVIE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genres").isArray())
                .andExpect(jsonPath("$.genres.length()").value(2))
                .andExpect(jsonPath("$.genres[0].name").value("Action"));

        verify(tmdbService).getGenres(MediaType.MOVIE);
    }

    @Test
    void shouldReturnSeriesGenres() throws Exception {
        // Arrange
        GenresDto genresDto = new GenresDto(List.of(
                new GenreDto(18L, "Drama"),
                new GenreDto(35L, "Comedy")
        ));

        when(tmdbService.getGenres(MediaType.TV_SERIES))
                .thenReturn(genresDto);

        // Act & Assert
        mockMvc.perform(get("/api/genres")
                        .param("type", "TV_SERIES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genres.length()").value(2))
                .andExpect(jsonPath("$.genres[0].name").value("Drama"));

        verify(tmdbService).getGenres(MediaType.TV_SERIES);
    }

    @Test
    void shouldReturnBadRequestForInvalidMediaType() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/genres")
                        .param("type", "INVALID"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(tmdbService);
    }

    @Test
    void shouldReturnBadRequestWhenMediaTypeIsMissing() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/genres"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(tmdbService);
    }
}