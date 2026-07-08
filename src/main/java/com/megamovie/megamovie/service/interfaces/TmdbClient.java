package com.megamovie.megamovie.service.interfaces;

import com.megamovie.megamovie.model.dto.TmdbCreditsResponse;
import com.megamovie.megamovie.model.dto.TmdbMovieDetailResponse;
import com.megamovie.megamovie.model.dto.TmdbSearchResponse;

public interface TmdbClient {

    TmdbSearchResponse search(String title);

    TmdbMovieDetailResponse getMovie(long movieId);

    TmdbCreditsResponse getCredits(long movieId);

}