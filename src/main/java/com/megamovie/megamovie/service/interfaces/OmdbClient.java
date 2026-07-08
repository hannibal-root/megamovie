package com.megamovie.megamovie.service.interfaces;

import com.megamovie.megamovie.model.dto.OmdbMovieDetailResponse;
import com.megamovie.megamovie.model.dto.OmdbSearchResponse;

public interface OmdbClient {

    OmdbSearchResponse search(String title);

    OmdbMovieDetailResponse getMovie(String imdbId);

}
