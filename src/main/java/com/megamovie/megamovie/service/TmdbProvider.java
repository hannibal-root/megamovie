package com.megamovie.megamovie.service;

import com.megamovie.megamovie.model.dto.MovieDto;
import com.megamovie.megamovie.model.dto.TmdbCreditsResponse;
import com.megamovie.megamovie.model.dto.TmdbCrewMember;
import com.megamovie.megamovie.model.dto.TmdbMovieDetailResponse;
import com.megamovie.megamovie.model.dto.TmdbMovieDto;
import com.megamovie.megamovie.model.dto.TmdbSearchResponse;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.interfaces.MovieProvider;
import com.megamovie.megamovie.service.interfaces.TmdbClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TmdbProvider implements MovieProvider {

    private final TmdbClient tmdbClient;

    @Override
    public ApiType getApiType() {
        return ApiType.TMDB;
    }

    @Override
    public List<MovieDto> search(String title) {

        log.info("Searching TMDB for title '{}'", title);

        TmdbSearchResponse response = tmdbClient.search(title);

        if (response == null ||
                response.getResults() == null ||
                response.getResults().isEmpty()) {

            log.info("No movies found in TMDB for '{}'", title);
            return List.of();
        }

        List<MovieDto> movies = response.getResults()
                .stream()
                .map(this::loadMovie)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        log.info("TMDB returned {} movie(s) for '{}'", movies.size(), title);

        return movies;
    }

    private Optional<MovieDto> loadMovie(TmdbMovieDto movie) {

        long movieId = movie.getId();

        try {
            log.debug("Loading TMDB details for movieId={}", movieId);

            TmdbMovieDetailResponse detail = tmdbClient.getMovie(movieId);

            if (detail == null) {
                log.warn("No movie details returned from TMDB for movieId={}", movieId);
                return Optional.empty();
            }

            TmdbCreditsResponse credits = tmdbClient.getCredits(movieId);

            List<String> directors = extractDirectors(credits);

            return Optional.of(
                    MovieDto.builder()
                            .title(detail.getTitle())
                            .year(extractYear(detail.getReleaseDate()))
                            .directors(directors)
                            .build()
            );

        } catch (Exception ex) {
            log.warn("Failed to load TMDB data for movieId={}", movieId, ex);
            return Optional.empty();
        }
    }

    private List<String> extractDirectors(TmdbCreditsResponse credits) {

        if (credits == null || credits.getCrew() == null) {
            return List.of();
        }

        return credits.getCrew()
                .stream()
                .filter(c -> "Director".equalsIgnoreCase(c.getJob()))
                .map(TmdbCrewMember::getName)
                .toList();
    }

    private String extractYear(String releaseDate) {

        if (releaseDate == null || releaseDate.isBlank()) {
            return null;
        }

        return releaseDate.substring(0, 4);
    }
}