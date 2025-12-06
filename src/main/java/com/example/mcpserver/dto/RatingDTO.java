package com.example.mcpserver.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Rating information from the product API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RatingDTO(
        @JsonProperty("rate") Double rate,
        @JsonProperty("count") Integer count
) {
}
