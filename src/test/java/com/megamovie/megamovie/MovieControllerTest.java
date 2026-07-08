package com.megamovie.megamovie;

import com.megamovie.megamovie.controller.MovieController;
import com.megamovie.megamovie.model.dto.MovieDto;
import com.megamovie.megamovie.model.dto.MovieResponse;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.interfaces.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovieService movieService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnMovies() throws Exception {

        MovieDto dto = MovieDto.builder()
                .title("Avatar")
                .year("2009")
                .directors(List.of("James Cameron"))
                .build();

        when(movieService.search("Avatar", ApiType.OMDB))
                .thenReturn(new MovieResponse(List.of(dto)));

        mockMvc.perform(
                        get("/movies/Avatar")
                                .param("api", "OMDB")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movies[0].Title").value("Avatar"))
                .andExpect(jsonPath("$.movies[0].Year").value("2009"))
                .andExpect(jsonPath("$.movies[0].Director[0]").value("James Cameron"));

        verify(movieService).search("Avatar", ApiType.OMDB);
    }

    @Test
    void shouldReturnEmptyMovieList() throws Exception {

        when(movieService.search(anyString(), any()))
                .thenReturn(new MovieResponse(List.of()));

        mockMvc.perform(
                        get("/movies/Test")
                                .param("api", "OMDB")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movies").isArray())
                .andExpect(jsonPath("$.movies").isEmpty());
    }

    @Test
    void shouldReturn400WhenApiMissing() throws Exception {

        mockMvc.perform(get("/movies/Avatar"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(movieService);
    }

    @Test
    void shouldInvokeServiceOnce() throws Exception {

        when(movieService.search(anyString(), any()))
                .thenReturn(new MovieResponse(List.of()));

        mockMvc.perform(
                        get("/movies/Avatar")
                                .param("api", "OMDB")
                )
                .andExpect(status().isOk());

        verify(movieService, times(1))
                .search("Avatar", ApiType.OMDB);
    }

}