package com.megamovie.megamovie;

import com.megamovie.megamovie.model.dto.*;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.TmdbProvider;
import com.megamovie.megamovie.service.interfaces.TmdbClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TmdbProviderTest {

    @Mock
    private TmdbClient tmdbClient;

    private TmdbProvider provider;

    @BeforeEach
    void setUp() {
        provider = new TmdbProvider(tmdbClient);
    }

    @Test
    void shouldReturnCorrectApiType() {
        assertEquals(ApiType.TMDB, provider.getApiType());
    }

    @Test
    void shouldReturnMappedMovie() {

        TmdbMovieDto movie = new TmdbMovieDto();
        movie.setId(1L);

        TmdbSearchResponse response = new TmdbSearchResponse();
        response.setResults(List.of(movie));

        TmdbMovieDetailResponse detail = new TmdbMovieDetailResponse();
        detail.setTitle("Avatar");
        detail.setReleaseDate("2009-12-18");

        TmdbCrewMember director = new TmdbCrewMember();
        director.setJob("Director");
        director.setName("James Cameron");

        TmdbCreditsResponse credits = new TmdbCreditsResponse();
        credits.setCrew(List.of(director));

        when(tmdbClient.search("Avatar")).thenReturn(response);
        when(tmdbClient.getMovie(1L)).thenReturn(detail);
        when(tmdbClient.getCredits(1L)).thenReturn(credits);

        List<MovieDto> result = provider.search("Avatar");

        assertEquals(1, result.size());

        MovieDto dto = result.get(0);

        assertEquals("Avatar", dto.getTitle());
        assertEquals("2009", dto.getYear());
        assertEquals(List.of("James Cameron"), dto.getDirectors());
    }

    @Test
    void shouldReturnEmptyListWhenSearchResponseIsNull() {

        when(tmdbClient.search(anyString())).thenReturn(null);

        List<MovieDto> result = provider.search("Avatar");

        assertTrue(result.isEmpty());

        verify(tmdbClient).search("Avatar");
        verify(tmdbClient, never()).getMovie(anyLong());
    }

    @Test
    void shouldReturnEmptyListWhenSearchResultIsEmpty() {

        TmdbSearchResponse response = new TmdbSearchResponse();
        response.setResults(List.of());

        when(tmdbClient.search(anyString())).thenReturn(response);

        List<MovieDto> result = provider.search("Avatar");

        assertTrue(result.isEmpty());

        verify(tmdbClient).search("Avatar");
        verifyNoMoreInteractions(tmdbClient);
    }

    @Test
    void shouldSkipMovieWhenDetailIsNull() {

        TmdbMovieDto movie = new TmdbMovieDto();
        movie.setId(10L);

        TmdbSearchResponse response = new TmdbSearchResponse();
        response.setResults(List.of(movie));

        when(tmdbClient.search(anyString())).thenReturn(response);
        when(tmdbClient.getMovie(10L)).thenReturn(null);

        List<MovieDto> result = provider.search("Avatar");

        assertTrue(result.isEmpty());

        verify(tmdbClient, never()).getCredits(anyLong());
    }

    @Test
    void shouldReturnEmptyDirectorListWhenCreditsAreNull() {

        TmdbMovieDto movie = new TmdbMovieDto();
        movie.setId(10L);

        TmdbSearchResponse response = new TmdbSearchResponse();
        response.setResults(List.of(movie));

        TmdbMovieDetailResponse detail = new TmdbMovieDetailResponse();
        detail.setTitle("Avatar");
        detail.setReleaseDate("2009-12-18");

        when(tmdbClient.search(anyString())).thenReturn(response);
        when(tmdbClient.getMovie(10L)).thenReturn(detail);
        when(tmdbClient.getCredits(10L)).thenReturn(null);

        List<MovieDto> result = provider.search("Avatar");

        assertTrue(result.get(0).getDirectors().isEmpty());
    }

    @Test
    void shouldIgnoreNonDirectorCrewMembers() {

        TmdbMovieDto movie = new TmdbMovieDto();
        movie.setId(10L);

        TmdbSearchResponse response = new TmdbSearchResponse();
        response.setResults(List.of(movie));

        TmdbMovieDetailResponse detail = new TmdbMovieDetailResponse();
        detail.setTitle("Movie");
        detail.setReleaseDate("2023-01-01");

        TmdbCrewMember actor = new TmdbCrewMember();
        actor.setJob("Actor");
        actor.setName("Tom Cruise");

        TmdbCrewMember producer = new TmdbCrewMember();
        producer.setJob("Producer");
        producer.setName("Producer");

        TmdbCreditsResponse credits = new TmdbCreditsResponse();
        credits.setCrew(List.of(actor, producer));

        when(tmdbClient.search(anyString())).thenReturn(response);
        when(tmdbClient.getMovie(anyLong())).thenReturn(detail);
        when(tmdbClient.getCredits(anyLong())).thenReturn(credits);

        List<MovieDto> result = provider.search("Movie");

        assertTrue(result.get(0).getDirectors().isEmpty());
    }

    @Test
    void shouldReturnMultipleDirectors() {

        TmdbMovieDto movie = new TmdbMovieDto();
        movie.setId(10L);

        TmdbSearchResponse response = new TmdbSearchResponse();
        response.setResults(List.of(movie));

        TmdbMovieDetailResponse detail = new TmdbMovieDetailResponse();
        detail.setTitle("Movie");
        detail.setReleaseDate("2023-01-01");

        TmdbCrewMember d1 = new TmdbCrewMember();
        d1.setJob("Director");
        d1.setName("John Doe");

        TmdbCrewMember d2 = new TmdbCrewMember();
        d2.setJob("Director");
        d2.setName("Jane Doe");

        TmdbCreditsResponse credits = new TmdbCreditsResponse();
        credits.setCrew(List.of(d1, d2));

        when(tmdbClient.search(anyString())).thenReturn(response);
        when(tmdbClient.getMovie(anyLong())).thenReturn(detail);
        when(tmdbClient.getCredits(anyLong())).thenReturn(credits);

        List<MovieDto> result = provider.search("Movie");

        assertEquals(2, result.get(0).getDirectors().size());
    }

    @Test
    void shouldReturnNullYearWhenReleaseDateMissing() {

        TmdbMovieDto movie = new TmdbMovieDto();
        movie.setId(10L);

        TmdbSearchResponse response = new TmdbSearchResponse();
        response.setResults(List.of(movie));

        TmdbMovieDetailResponse detail = new TmdbMovieDetailResponse();
        detail.setTitle("Movie");
        detail.setReleaseDate(null);

        when(tmdbClient.search(anyString())).thenReturn(response);
        when(tmdbClient.getMovie(anyLong())).thenReturn(detail);
        when(tmdbClient.getCredits(anyLong())).thenReturn(new TmdbCreditsResponse());

        List<MovieDto> result = provider.search("Movie");

        assertNull(result.get(0).getYear());
    }

    @Test
    void shouldCallApisInCorrectOrder() {

        TmdbMovieDto movie = new TmdbMovieDto();
        movie.setId(99L);

        TmdbSearchResponse response = new TmdbSearchResponse();
        response.setResults(List.of(movie));

        when(tmdbClient.search(anyString())).thenReturn(response);
        when(tmdbClient.getMovie(anyLong())).thenReturn(new TmdbMovieDetailResponse());
        when(tmdbClient.getCredits(anyLong())).thenReturn(new TmdbCreditsResponse());

        provider.search("Movie");

        InOrder inOrder = inOrder(tmdbClient);

        inOrder.verify(tmdbClient).search("Movie");
        inOrder.verify(tmdbClient).getMovie(99L);
        inOrder.verify(tmdbClient).getCredits(99L);
    }
}