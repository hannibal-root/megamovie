package com.megamovie.megamovie.controller;

import com.megamovie.megamovie.model.dto.MovieResponse;
import com.megamovie.megamovie.model.enums.ApiType;
import com.megamovie.megamovie.service.interfaces.MovieService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
@Validated
public class MovieController {

    private final MovieService movieService;

    @GetMapping("/{title}")
    public MovieResponse searchMovies(
            @PathVariable @NotBlank String title,
            @RequestParam ApiType api) {

        log.info("Incoming search request. title='{}', api={}", title, api);

        return movieService.search(title, api);
    }
}