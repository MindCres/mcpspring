package com.example.mcpserver.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Data Transfer Object for Product from external API.
 * Maps to the FakeStore API response structure.
 * API: https://fakestoreapi.com/products
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductDTO(
        @JsonProperty("id") Long id,
        @JsonProperty("title") String title,
        @JsonProperty("price") Double price,
        @JsonProperty("description") String description,
        @JsonProperty("category") String category,
        @JsonProperty("image") String imageUrl,
        @JsonProperty("rating") RatingDTO rating
) {
    public String toFormattedString() {
        return String.format(
                "[%d] %s - $%.2f | Category: %s | Rating: %.1f/5 (%d reviews)",
                id, title, price, category,
                rating != null ? rating.rate() : 0.0,
                rating != null ? rating.count() : 0
        );
    }
}
