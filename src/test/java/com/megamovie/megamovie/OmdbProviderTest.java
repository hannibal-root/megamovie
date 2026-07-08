package com.megamovie.megamovie;

import com.megamovie.megamovie.model.dto.MovieDto;
import com.megamovie.megamovie.model.dto.OmdbMovieDetailResponse;
import com.megamovie.megamovie.model.dto.OmdbSearchMovieDto;
import com.megamovie.megamovie.model.dto.OmdbSearchResponse;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.OmdbProvider;
import com.megamovie.megamovie.service.interfaces.OmdbClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OmdbProviderTest {

    @Mock
    private OmdbClient omdbClient;

    private OmdbProvider provider;

    @BeforeEach
    void setUp() {
        provider = new OmdbProvider(omdbClient);
    }

    @Test
    void shouldReturnCorrectApiType() {

        assertEquals(ApiType.OMDB, provider.getApiType());
    }

    @Test
    void shouldReturnMappedMovie() {

        OmdbSearchMovieDto searchMovie = new OmdbSearchMovieDto();
        searchMovie.setImdbId("tt0499549");

        OmdbSearchResponse response = new OmdbSearchResponse();
        response.setSearch(List.of(searchMovie));

        OmdbMovieDetailResponse detail = new OmdbMovieDetailResponse();
        detail.setTitle("Avatar");
        detail.setYear("2009");
        detail.setDirector("James Cameron");

        when(omdbClient.search("Avatar"))
                .thenReturn(response);

        when(omdbClient.getMovie("tt0499549"))
                .thenReturn(detail);

        List<MovieDto> result = provider.search("Avatar");

        assertEquals(1, result.size());

        MovieDto movie = result.get(0);

        assertEquals("Avatar", movie.getTitle());
        assertEquals("2009", movie.getYear());
        assertEquals(List.of("James Cameron"), movie.getDirectors());

        verify(omdbClient).search("Avatar");
        verify(omdbClient).getMovie("tt0499549");
    }

    @Test
    void shouldReturnMultipleDirectors() {

        OmdbSearchMovieDto searchMovie = new OmdbSearchMovieDto();
        searchMovie.setImdbId("tt123");

        OmdbSearchResponse response = new OmdbSearchResponse();
        response.setSearch(List.of(searchMovie));

        OmdbMovieDetailResponse detail = new OmdbMovieDetailResponse();
        detail.setTitle("Movie");
        detail.setYear("2020");
        detail.setDirector("John Doe, Jane Doe");

        when(omdbClient.search(anyString()))
                .thenReturn(response);

        when(omdbClient.getMovie(anyString()))
                .thenReturn(detail);

        List<MovieDto> result = provider.search("Movie");

        assertEquals(2, result.get(0).getDirectors().size());
        assertEquals("John Doe", result.get(0).getDirectors().get(0));
        assertEquals("Jane Doe", result.get(0).getDirectors().get(1));
    }

    @Test
    void shouldReturnEmptyListWhenSearchResponseIsNull() {

        when(omdbClient.search(anyString()))
                .thenReturn(null);

        List<MovieDto> result = provider.search("Avatar");

        assertTrue(result.isEmpty());

        verify(omdbClient).search("Avatar");
        verify(omdbClient, never()).getMovie(anyString());
    }

    @Test
    void shouldReturnEmptyListWhenSearchIsEmpty() {

        OmdbSearchResponse response = new OmdbSearchResponse();
        response.setSearch(List.of());

        when(omdbClient.search(anyString()))
                .thenReturn(response);

        List<MovieDto> result = provider.search("Avatar");

        assertTrue(result.isEmpty());

        verify(omdbClient).search("Avatar");
        verifyNoMoreInteractions(omdbClient);
    }

    @Test
    void shouldSkipMovieWhenDetailIsNull() {

        OmdbSearchMovieDto searchMovie = new OmdbSearchMovieDto();
        searchMovie.setImdbId("tt123");

        OmdbSearchResponse response = new OmdbSearchResponse();
        response.setSearch(List.of(searchMovie));

        when(omdbClient.search(anyString()))
                .thenReturn(response);

        when(omdbClient.getMovie(anyString()))
                .thenReturn(null);

        List<MovieDto> result = provider.search("Movie");

        assertTrue(result.isEmpty());

        verify(omdbClient).getMovie("tt123");
    }

    @Test
    void shouldCallSearchBeforeDetailRequest() {

        OmdbSearchMovieDto searchMovie = new OmdbSearchMovieDto();
        searchMovie.setImdbId("tt123");

        OmdbSearchResponse response = new OmdbSearchResponse();
        response.setSearch(List.of(searchMovie));

        OmdbMovieDetailResponse detail = new OmdbMovieDetailResponse();
        detail.setTitle("Movie");
        detail.setYear("2020");
        detail.setDirector("Director");

        when(omdbClient.search(anyString()))
                .thenReturn(response);

        when(omdbClient.getMovie(anyString()))
                .thenReturn(detail);

        provider.search("Movie");

        InOrder inOrder = inOrder(omdbClient);

        inOrder.verify(omdbClient).search("Movie");
        inOrder.verify(omdbClient).getMovie("tt123");
    }

    @Test
    void shouldTrimDirectorNames() {

        OmdbSearchMovieDto searchMovie = new OmdbSearchMovieDto();
        searchMovie.setImdbId("tt123");

        OmdbSearchResponse response = new OmdbSearchResponse();
        response.setSearch(List.of(searchMovie));

        OmdbMovieDetailResponse detail = new OmdbMovieDetailResponse();
        detail.setTitle("Movie");
        detail.setYear("2024");
        detail.setDirector(" John Doe ,  Jane Doe ");

        when(omdbClient.search(anyString()))
                .thenReturn(response);

        when(omdbClient.getMovie(anyString()))
                .thenReturn(detail);

        List<MovieDto> result = provider.search("Movie");

        assertEquals(
                List.of("John Doe", "Jane Doe"),
                result.get(0).getDirectors()
        );
    }
}