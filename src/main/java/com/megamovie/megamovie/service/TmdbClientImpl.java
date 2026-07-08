package com.megamovie.megamovie.service;

import com.megamovie.megamovie.exception.ExternalApiException;
import com.megamovie.megamovie.model.dto.TmdbCreditsResponse;
import com.megamovie.megamovie.model.dto.TmdbMovieDetailResponse;
import com.megamovie.megamovie.model.dto.TmdbSearchResponse;
import com.megamovie.megamovie.service.interfaces.TmdbClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class TmdbClientImpl implements TmdbClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final WebClient tmdbWebClient;

    @Value("${movie.tmdb.api-key}")
    private String apiKey;

    @Override
    public TmdbSearchResponse search(String title) {

        log.debug("Searching TMDB for '{}'", title);

        try {
            return tmdbWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/movie")
                            .queryParam("api_key", apiKey)
                            .queryParam("query", title)
                            .queryParam("include_adult", true)
                            .build())
                    .retrieve()
                    .onStatus(
                            HttpStatusCode::isError,
                            response -> response.bodyToMono(String.class)
                                    .map(body -> new ExternalApiException("TMDB search failed: " + body))
                    )
                    .bodyToMono(TmdbSearchResponse.class)
                    .block(TIMEOUT);

        } catch (Exception ex) {
            throw new ExternalApiException(
                    "Failed to search TMDB for title: " + title, ex);
        }
    }

    @Override
    public TmdbMovieDetailResponse getMovie(long movieId) {

        log.debug("Loading TMDB movie details for movieId={}", movieId);

        try {
            return tmdbWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/movie/{id}")
                            .queryParam("api_key", apiKey)
                            .build(movieId))
                    .retrieve()
                    .onStatus(
                            HttpStatusCode::isError,
                            response -> response.bodyToMono(String.class)
                                    .map(body -> new ExternalApiException("TMDB detail request failed: " + body))
                    )
                    .bodyToMono(TmdbMovieDetailResponse.class)
                    .block(TIMEOUT);

        } catch (Exception ex) {
            throw new ExternalApiException(
                    "Failed to load TMDB movie: " + movieId, ex);
        }
    }

    @Override
    public TmdbCreditsResponse getCredits(long movieId) {

        log.debug("Loading TMDB credits for movieId={}", movieId);

        try {
            return tmdbWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/movie/{id}/credits")
                            .queryParam("api_key", apiKey)
                            .build(movieId))
                    .retrieve()
                    .onStatus(
                            HttpStatusCode::isError,
                            response -> response.bodyToMono(String.class)
                                    .map(body -> new ExternalApiException("TMDB credits request failed: " + body))
                    )
                    .bodyToMono(TmdbCreditsResponse.class)
                    .block(TIMEOUT);

        } catch (Exception ex) {
            throw new ExternalApiException(
                    "Failed to load TMDB credits: " + movieId, ex);
        }
    }
}