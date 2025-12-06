package com.example.mcpserver.service;

import com.example.mcpserver.client.ProductApiClient;
import com.example.mcpserver.dto.ProductDTO;
import com.example.mcpserver.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Product Catalog Service - A REAL Microservice Example
 *
 * This service demonstrates proper microservice patterns:
 * - Fetches data from external REST API (FakeStore API)
 * - Uses WebClient for non-blocking HTTP calls
 * - Implements caching for performance
 * - Proper error handling with custom exceptions
 * - Logging for observability
 *
 * External API: https://fakestoreapi.com
 */
@Service
public class ProductCatalogService {

    private static final Logger log = LoggerFactory.getLogger(ProductCatalogService.class);

    private final ProductApiClient productApiClient;

    public ProductCatalogService(ProductApiClient productApiClient) {
        this.productApiClient = productApiClient;
    }

    /**
     * Get all products from the catalog.
     */
    @Tool(name = "catalog_get_all_products",
            description = "Get all products from the product catalog. Returns products with id, title, price, description, category, and rating.")
    public List<ProductDTO> getAllProducts() {
        log.info("MCP Tool called: catalog_get_all_products");
        try {
            return productApiClient.getAllProducts();
        } catch (ApiException e) {
            log.error("Failed to get all products: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Get a specific product by its ID.
     */
    @Tool(name = "catalog_get_product_by_id",
            description = "Get detailed information about a specific product by its ID. Returns full product details including rating.")
    public ProductDTO getProductById(
            @ToolParam(description = "The product ID (1-20)") Long productId) {
        log.info("MCP Tool called: catalog_get_product_by_id with id={}", productId);
        try {
            return productApiClient.getProductById(productId);
        } catch (ApiException e) {
            log.error("Failed to get product {}: {}", productId, e.getMessage());
            return null;
        }
    }

    /**
     * Get all available product categories.
     */
    @Tool(name = "catalog_get_categories",
            description = "Get all available product categories in the catalog.")
    public List<String> getCategories() {
        log.info("MCP Tool called: catalog_get_categories");
        try {
            return productApiClient.getAllCategories();
        } catch (ApiException e) {
            log.error("Failed to get categories: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Get products by category.
     */
    @Tool(name = "catalog_get_products_by_category",
            description = "Get all products in a specific category. Available categories: electronics, jewelery, men's clothing, women's clothing.")
    public List<ProductDTO> getProductsByCategory(
            @ToolParam(description = "The category name (e.g., electronics, jewelery, men's clothing, women's clothing)") String category) {
        log.info("MCP Tool called: catalog_get_products_by_category with category={}", category);
        try {
            return productApiClient.getProductsByCategory(category);
        } catch (ApiException e) {
            log.error("Failed to get products for category {}: {}", category, e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Search products by price range.
     */
    @Tool(name = "catalog_search_by_price",
            description = "Search for products within a specific price range. Returns products sorted by price.")
    public List<ProductDTO> searchByPriceRange(
            @ToolParam(description = "Minimum price in USD") Double minPrice,
            @ToolParam(description = "Maximum price in USD") Double maxPrice) {
        log.info("MCP Tool called: catalog_search_by_price with range ${}-${}", minPrice, maxPrice);
        try {
            return productApiClient.getAllProducts().stream()
                    .filter(p -> p.price() >= minPrice && p.price() <= maxPrice)
                    .sorted(Comparator.comparing(ProductDTO::price))
                    .collect(Collectors.toList());
        } catch (ApiException e) {
            log.error("Failed to search by price range: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Get top-rated products.
     */
    @Tool(name = "catalog_get_top_rated",
            description = "Get the top-rated products from the catalog. Returns products sorted by rating (highest first).")
    public List<ProductDTO> getTopRatedProducts(
            @ToolParam(description = "Number of top products to return (max 20)") Integer limit) {
        log.info("MCP Tool called: catalog_get_top_rated with limit={}", limit);
        try {
            int actualLimit = Math.min(limit != null ? limit : 5, 20);
            return productApiClient.getAllProducts().stream()
                    .filter(p -> p.rating() != null)
                    .sorted((a, b) -> Double.compare(b.rating().rate(), a.rating().rate()))
                    .limit(actualLimit)
                    .collect(Collectors.toList());
        } catch (ApiException e) {
            log.error("Failed to get top rated products: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Search products by keyword in title or description.
     */
    @Tool(name = "catalog_search_products",
            description = "Search for products by keyword. Searches in product title and description.")
    public List<ProductDTO> searchProducts(
            @ToolParam(description = "Search keyword to find in product title or description") String keyword) {
        log.info("MCP Tool called: catalog_search_products with keyword={}", keyword);
        try {
            String lowerKeyword = keyword.toLowerCase();
            return productApiClient.getAllProducts().stream()
                    .filter(p ->
                            (p.title() != null && p.title().toLowerCase().contains(lowerKeyword)) ||
                            (p.description() != null && p.description().toLowerCase().contains(lowerKeyword)))
                    .collect(Collectors.toList());
        } catch (ApiException e) {
            log.error("Failed to search products: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Get product statistics by category.
     */
    @Tool(name = "catalog_get_statistics",
            description = "Get catalog statistics including product count, average price, and price range per category.")
    public Map<String, Object> getCatalogStatistics() {
        log.info("MCP Tool called: catalog_get_statistics");
        try {
            List<ProductDTO> allProducts = productApiClient.getAllProducts();

            // Group by category
            Map<String, List<ProductDTO>> byCategory = allProducts.stream()
                    .collect(Collectors.groupingBy(ProductDTO::category));

            // Build statistics per category
            Map<String, Map<String, Object>> categoryStats = byCategory.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> {
                                List<ProductDTO> products = e.getValue();
                                double avgPrice = products.stream()
                                        .mapToDouble(ProductDTO::price)
                                        .average()
                                        .orElse(0.0);
                                double minPrice = products.stream()
                                        .mapToDouble(ProductDTO::price)
                                        .min()
                                        .orElse(0.0);
                                double maxPrice = products.stream()
                                        .mapToDouble(ProductDTO::price)
                                        .max()
                                        .orElse(0.0);
                                double avgRating = products.stream()
                                        .filter(p -> p.rating() != null)
                                        .mapToDouble(p -> p.rating().rate())
                                        .average()
                                        .orElse(0.0);

                                return Map.of(
                                        "productCount", products.size(),
                                        "averagePrice", Math.round(avgPrice * 100.0) / 100.0,
                                        "minPrice", minPrice,
                                        "maxPrice", maxPrice,
                                        "averageRating", Math.round(avgRating * 10.0) / 10.0
                                );
                            }
                    ));

            return Map.of(
                    "totalProducts", allProducts.size(),
                    "totalCategories", byCategory.size(),
                    "categoryStatistics", categoryStats
            );
        } catch (ApiException e) {
            log.error("Failed to get statistics: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    /**
     * Compare multiple products.
     */
    @Tool(name = "catalog_compare_products",
            description = "Compare multiple products by their IDs. Returns side-by-side comparison of product details.")
    public List<ProductDTO> compareProducts(
            @ToolParam(description = "Comma-separated list of product IDs to compare (e.g., '1,2,3')") String productIds) {
        log.info("MCP Tool called: catalog_compare_products with ids={}", productIds);
        try {
            String[] ids = productIds.split(",");
            return java.util.Arrays.stream(ids)
                    .map(String::trim)
                    .map(Long::parseLong)
                    .map(id -> {
                        try {
                            return productApiClient.getProductById(id);
                        } catch (Exception e) {
                            log.warn("Could not fetch product {}: {}", id, e.getMessage());
                            return null;
                        }
                    })
                    .filter(p -> p != null)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Failed to compare products: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
