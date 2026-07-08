package com.megamovie.megamovie;

import com.megamovie.megamovie.controller.MovieController;
import com.megamovie.megamovie.exception.ExternalApiException;
import com.megamovie.megamovie.exception.GlobalExceptionHandler;
import com.megamovie.megamovie.exception.UnsupportedApiException;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.interfaces.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
@Import(GlobalExceptionHandler.class)
public class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovieService movieService;

    @Test
    void shouldReturn400ForUnsupportedApi() throws Exception {

        when(movieService.search("Avatar", ApiType.OMDB))
                .thenThrow(new UnsupportedApiException(ApiType.OMDB));

        mockMvc.perform(
                        get("/movies/Avatar")
                                .param("api", "OMDB")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void shouldReturn503ForExternalApiError() throws Exception {

        when(movieService.search("Avatar", ApiType.OMDB))
                .thenThrow(new ExternalApiException("TMDB unavailable"));

        mockMvc.perform(
                        get("/movies/Avatar")
                                .param("api", "OMDB")
                )
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void shouldReturn500ForUnexpectedException() throws Exception {

        when(movieService.search("Avatar", ApiType.OMDB))
                .thenThrow(new RuntimeException("Unexpected"));

        mockMvc.perform(
                        get("/movies/Avatar")
                                .param("api", "OMDB")
                )
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }

}