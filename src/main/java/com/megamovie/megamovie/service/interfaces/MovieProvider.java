package com.megamovie.megamovie.service.interfaces;

import com.megamovie.megamovie.model.dto.MovieDto;
import com.megamovie.megamovie.model.enums.ApiType;

import java.util.List;

public interface MovieProvider {

    ApiType getApiType();

    List<MovieDto> search(String title);

}