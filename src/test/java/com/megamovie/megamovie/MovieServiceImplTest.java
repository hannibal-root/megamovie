package com.megamovie.megamovie;

import com.megamovie.megamovie.exception.UnsupportedApiException;
import com.megamovie.megamovie.model.dto.MovieDto;
import com.megamovie.megamovie.model.dto.MovieResponse;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.MovieServiceImpl;
import com.megamovie.megamovie.service.SearchHistoryService;
import com.megamovie.megamovie.service.interfaces.MovieProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceImplTest {

    @Mock
    private MovieProvider omdbProvider;

    @Mock
    private SearchHistoryService searchHistoryService;

    private MovieServiceImpl movieService;

    @BeforeEach
    void setUp() {
        when(omdbProvider.getApiType()).thenReturn(ApiType.OMDB);

        movieService = new MovieServiceImpl(
                List.of(omdbProvider),
                searchHistoryService
        );
    }

    @Test
    void shouldReturnMoviesFromSelectedProvider() {

        MovieDto movie = MovieDto.builder()
                .title("Avatar")
                .year("2009")
                .directors(List.of("James Cameron"))
                .build();

        when(omdbProvider.search("Avatar"))
                .thenReturn(List.of(movie));

        MovieResponse response =
                movieService.search("Avatar", ApiType.OMDB);

        assertNotNull(response);
        assertEquals(1, response.getMovies().size());
        assertEquals("Avatar", response.getMovies().get(0).getTitle());

        verify(omdbProvider).search("Avatar");
        verify(searchHistoryService)
                .saveSearchAsync("Avatar", ApiType.OMDB);
    }

    @Test
    void shouldReturnEmptyMovieList() {

        when(omdbProvider.search("Unknown"))
                .thenReturn(List.of());

        MovieResponse response =
                movieService.search("Unknown", ApiType.OMDB);

        assertNotNull(response);
        assertTrue(response.getMovies().isEmpty());

        verify(omdbProvider).search("Unknown");
        verify(searchHistoryService)
                .saveSearchAsync("Unknown", ApiType.OMDB);
    }

    @Test
    void shouldThrowUnsupportedApiException() {

        assertThrows(
                UnsupportedApiException.class,
                () -> movieService.search("Avatar", ApiType.TMDB)
        );

        verifyNoInteractions(searchHistoryService);
    }

    @Test
    void shouldInvokeProviderExactlyOnce() {

        when(omdbProvider.search(anyString()))
                .thenReturn(List.of());

        movieService.search("Batman", ApiType.OMDB);

        verify(omdbProvider, times(1))
                .search("Batman");
    }

    @Test
    void shouldSaveCorrectSearchHistory() {

        when(omdbProvider.search(anyString()))
                .thenReturn(List.of());

        movieService.search("Interstellar", ApiType.OMDB);

        ArgumentCaptor<String> titleCaptor =
                ArgumentCaptor.forClass(String.class);

        ArgumentCaptor<ApiType> apiCaptor =
                ArgumentCaptor.forClass(ApiType.class);

        verify(searchHistoryService)
                .saveSearchAsync(titleCaptor.capture(), apiCaptor.capture());

        assertEquals("Interstellar", titleCaptor.getValue());
        assertEquals(ApiType.OMDB, apiCaptor.getValue());
    }

    @Test
    void shouldCallProviderBeforeSavingHistory() {

        when(omdbProvider.search(anyString()))
                .thenReturn(List.of());

        movieService.search("Inception", ApiType.OMDB);

        InOrder inOrder =
                inOrder(omdbProvider, searchHistoryService);

        inOrder.verify(omdbProvider)
                .search("Inception");

        inOrder.verify(searchHistoryService)
                .saveSearchAsync("Inception", ApiType.OMDB);
    }
}