package com.megamovie.megamovie.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TmdbCreditsResponse {

    @JsonProperty("crew")
    private List<TmdbCrewMember> crew;
}