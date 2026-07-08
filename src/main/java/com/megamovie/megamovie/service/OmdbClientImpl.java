package com.megamovie.megamovie.service;

import com.megamovie.megamovie.exception.ExternalApiException;
import com.megamovie.megamovie.model.dto.OmdbMovieDetailResponse;
import com.megamovie.megamovie.model.dto.OmdbSearchResponse;
import com.megamovie.megamovie.service.interfaces.OmdbClient;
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
public class OmdbClientImpl implements OmdbClient {

    private final WebClient omdbWebClient;

    @Value("${movie.omdb.api-key}")
    private String apiKey;

    @Override
    public OmdbSearchResponse search(String title) {

        log.debug("Searching OMDb for '{}'", title);

        try {
            return omdbWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("s", title)
                            .queryParam("apikey", apiKey)
                            .build())
                    .retrieve()
                    .onStatus(
                            HttpStatusCode::isError,
                            response -> response.bodyToMono(String.class)
                                    .map(body -> new ExternalApiException(
                                            "OMDb search failed: " + body))
                    )
                    .bodyToMono(OmdbSearchResponse.class)
                    .block(Duration.ofSeconds(5));

        } catch (Exception ex) {
            throw new ExternalApiException(
                    "Failed to search OMDb for title: " + title, ex);
        }
    }

    @Override
    public OmdbMovieDetailResponse getMovie(String imdbId) {

        log.debug("Loading OMDb movie '{}'", imdbId);

        try {

            return omdbWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("i", imdbId)
                            .queryParam("apikey", apiKey)
                            .build())
                    .retrieve()
                    .onStatus(
                            HttpStatusCode::isError,
                            response -> response.bodyToMono(String.class)
                                    .map(body -> new ExternalApiException(
                                            "OMDb movie request failed: " + body))
                    )
                    .bodyToMono(OmdbMovieDetailResponse.class)
                    .block(Duration.ofSeconds(5));

        } catch (Exception ex) {

            throw new ExternalApiException(
                    "Failed to load OMDb movie: " + imdbId, ex);
        }
    }
}