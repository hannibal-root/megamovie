package com.megamovie.megamovie.exception;

import com.megamovie.megamovie.model.enums.ApiType;

public class UnsupportedApiException extends RuntimeException {

    public UnsupportedApiException(ApiType api) {
        super("Unsupported API: " + api);
    }
}