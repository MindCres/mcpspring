package com.example.mcpserver.client;

import com.example.mcpserver.dto.ProductDTO;
import com.example.mcpserver.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * REST API Client for the FakeStore Product API.
 * Demonstrates real microservice patterns:
 * - WebClient for non-blocking HTTP calls
 * - Caching with Caffeine
 * - Error handling and timeouts
 * - Logging
 */
@Component
public class ProductApiClient {

    private static final Logger log = LoggerFactory.getLogger(ProductApiClient.class);
    private static final String API_NAME = "FakeStoreAPI";

    private final WebClient webClient;
    private final Duration timeout;

    public ProductApiClient(
            WebClient.Builder webClientBuilder,
            @Value("${api.product.base-url:https://fakestoreapi.com}") String baseUrl,
            @Value("${api.product.timeout-seconds:10}") int timeoutSeconds) {

        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
        this.timeout = Duration.ofSeconds(timeoutSeconds);

        log.info("ProductApiClient initialized with baseUrl: {}", baseUrl);
    }

    /**
     * Fetch all products from the API.
     * Results are cached for performance.
     */
    @Cacheable(value = "products", key = "'all'")
    public List<ProductDTO> getAllProducts() {
        log.debug("Fetching all products from API");

        try {
            List<ProductDTO> products = webClient.get()
                    .uri("/products")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, response ->
                            Mono.error(new ApiException(
                                    "Failed to fetch products",
                                    API_NAME,
                                    response.statusCode().value())))
                    .bodyToFlux(ProductDTO.class)
                    .collectList()
                    .timeout(timeout)
                    .block();

            log.info("Successfully fetched {} products", products != null ? products.size() : 0);
            return products != null ? products : Collections.emptyList();

        } catch (ApiException e) {
            log.error("API error fetching products: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error fetching products: {}", e.getMessage());
            throw new ApiException("Failed to fetch products: " + e.getMessage(), API_NAME, e);
        }
    }

    /**
     * Fetch a single product by ID.
     */
    @Cacheable(value = "products", key = "#productId")
    public ProductDTO getProductById(Long productId) {
        log.debug("Fetching product with ID: {}", productId);

        try {
            ProductDTO product = webClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new ApiException(
                                    "Product not found: " + productId,
                                    API_NAME,
                                    response.statusCode().value())))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new ApiException(
                                    "Server error fetching product",
                                    API_NAME,
                                    response.statusCode().value())))
                    .bodyToMono(ProductDTO.class)
                    .timeout(timeout)
                    .block();

            log.info("Successfully fetched product: {}", productId);
            return product;

        } catch (ApiException e) {
            log.error("API error fetching product {}: {}", productId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error fetching product {}: {}", productId, e.getMessage());
            throw new ApiException("Failed to fetch product: " + e.getMessage(), API_NAME, e);
        }
    }

    /**
     * Fetch all product categories.
     */
    @Cacheable(value = "categories", key = "'all'")
    public List<String> getAllCategories() {
        log.debug("Fetching all categories from API");

        try {
            List<String> categories = webClient.get()
                    .uri("/products/categories")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, response ->
                            Mono.error(new ApiException(
                                    "Failed to fetch categories",
                                    API_NAME,
                                    response.statusCode().value())))
                    .bodyToFlux(String.class)
                    .collectList()
                    .timeout(timeout)
                    .block();

            log.info("Successfully fetched {} categories", categories != null ? categories.size() : 0);
            return categories != null ? categories : Collections.emptyList();

        } catch (Exception e) {
            log.error("Error fetching categories: {}", e.getMessage());
            throw new ApiException("Failed to fetch categories: " + e.getMessage(), API_NAME, e);
        }
    }

    /**
     * Fetch products by category.
     */
    @Cacheable(value = "products", key = "'category_' + #category")
    public List<ProductDTO> getProductsByCategory(String category) {
        log.debug("Fetching products for category: {}", category);

        try {
            List<ProductDTO> products = webClient.get()
                    .uri("/products/category/{category}", category)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, response ->
                            Mono.error(new ApiException(
                                    "Failed to fetch products for category: " + category,
                                    API_NAME,
                                    response.statusCode().value())))
                    .bodyToFlux(ProductDTO.class)
                    .collectList()
                    .timeout(timeout)
                    .block();

            log.info("Successfully fetched {} products for category: {}",
                    products != null ? products.size() : 0, category);
            return products != null ? products : Collections.emptyList();

        } catch (Exception e) {
            log.error("Error fetching products for category {}: {}", category, e.getMessage());
            throw new ApiException("Failed to fetch products for category: " + e.getMessage(), API_NAME, e);
        }
    }
}
