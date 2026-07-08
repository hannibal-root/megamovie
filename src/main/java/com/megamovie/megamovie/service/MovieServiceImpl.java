package com.megamovie.megamovie.service;

import com.megamovie.megamovie.exception.UnsupportedApiException;
import com.megamovie.megamovie.model.dto.MovieDto;
import com.megamovie.megamovie.model.dto.MovieResponse;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.interfaces.MovieProvider;
import com.megamovie.megamovie.service.interfaces.MovieService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MovieServiceImpl implements MovieService {

    private final Map<ApiType, MovieProvider> providers;
    private final SearchHistoryService searchHistoryService;

    public MovieServiceImpl(List<MovieProvider> providerList,
                            SearchHistoryService searchHistoryService) {

        this.providers = providerList.stream()
                .collect(Collectors.toMap(
                        MovieProvider::getApiType,
                        Function.identity()
                ));

        this.searchHistoryService = searchHistoryService;
    }

    @Override
    @Cacheable(value = "movies", key = "#api.name() + ':' + #title.toLowerCase(Locale.ROOT)", unless="#result.movies().isEmpty()")
    public MovieResponse search(String title, ApiType api) {

        MovieProvider provider = providers.get(api);

        if (provider == null) {
            throw new UnsupportedApiException(api);
        }

        List<MovieDto> movies = provider.search(title);

        // async logging (nem lassítja a választ)
        searchHistoryService.saveSearchAsync(title, api);

        return new MovieResponse(movies);
    }
}
