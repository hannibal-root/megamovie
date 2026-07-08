package com.megamovie.megamovie.service.interfaces;

import com.megamovie.megamovie.model.dto.MovieResponse;
import com.megamovie.megamovie.model.enums.ApiType;

public interface MovieService {

    MovieResponse search(String title, ApiType api);

}