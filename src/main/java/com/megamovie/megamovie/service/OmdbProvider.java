package com.megamovie.megamovie.service;

import com.megamovie.megamovie.model.dto.MovieDto;
import com.megamovie.megamovie.model.dto.OmdbMovieDetailResponse;
import com.megamovie.megamovie.model.dto.OmdbSearchMovieDto;
import com.megamovie.megamovie.model.dto.OmdbSearchResponse;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.interfaces.MovieProvider;
import com.megamovie.megamovie.service.interfaces.OmdbClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class OmdbProvider implements MovieProvider {

    private final OmdbClient omdbClient;

    @Override
    public ApiType getApiType() {
        return ApiType.OMDB;
    }

    @Override
    public List<MovieDto> search(String title) {

        log.debug("Searching OMDb for '{}'", title);

        OmdbSearchResponse response = omdbClient.search(title);

        if (response == null ||
                response.getSearch() == null ||
                response.getSearch().isEmpty()) {

            log.info("No movies found in OMDb for '{}'", title);
            return Collections.emptyList();
        }

        List<MovieDto> movies = response.getSearch()
                .stream()
                .map(this::loadMovie)
                .filter(Objects::nonNull)
                .toList();

        log.info("OMDb returned {} movie(s) for '{}'", movies.size(), title);

        return movies;
    }

    private MovieDto loadMovie(OmdbSearchMovieDto movie) {

        OmdbMovieDetailResponse detail =
                omdbClient.getMovie(movie.getImdbId());

        if (detail == null) {
            return null;
        }

        return MovieDto.builder()
                .title(detail.getTitle())
                .year(detail.getYear())
                .directors(parseDirectors(detail.getDirector()))
                .build();
    }

    private List<String> parseDirectors(String director) {

        if (director == null || director.isBlank()) {
            return Collections.emptyList();
        }

        return List.of(director.split(","))
                .stream()
                .map(String::trim)
                .toList();
    }
}