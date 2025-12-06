package com.example.mcpserver.controller;

import com.example.mcpserver.model.PhoneModel;
import com.example.mcpserver.model.MobilePlan;
import com.example.mcpserver.dto.ProductDTO;
import com.example.mcpserver.service.PhoneService;
import com.example.mcpserver.service.PlanService;
import com.example.mcpserver.service.ProductCatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API wrapper for MCP tools.
 * Allows any HTTP client (including ChatGPT via function calling) to access tools.
 *
 * This is an alternative to MCP protocol for LLMs that don't support MCP natively.
 */
@RestController
@RequestMapping("/api/tools")
public class ToolRestController {

    private final PhoneService phoneService;
    private final PlanService planService;
    private final ProductCatalogService productCatalogService;

    public ToolRestController(PhoneService phoneService,
                              PlanService planService,
                              ProductCatalogService productCatalogService) {
        this.phoneService = phoneService;
        this.planService = planService;
        this.productCatalogService = productCatalogService;
    }

    // ==================== API Index ====================

    @GetMapping
    public Map<String, Object> index() {
        return Map.of(
            "name", "Shop MCP Tools REST API",
            "version", "1.0.0",
            "endpoints", Map.of(
                "phones", Map.of(
                    "GET /api/tools/phones", "Get all phones",
                    "GET /api/tools/phones/brand/{brand}", "Get phones by brand (Apple, Samsung, Google, Xiaomi)",
                    "GET /api/tools/phones/{id}", "Get phone by ID",
                    "GET /api/tools/phones/search?minPrice=X&maxPrice=Y", "Search by price range",
                    "GET /api/tools/phones/in-stock", "Get in-stock phones"
                ),
                "plans", Map.of(
                    "GET /api/tools/plans", "Get all plans",
                    "GET /api/tools/plans/category/{category}", "Get plans by category",
                    "GET /api/tools/plans/{id}", "Get plan by ID",
                    "GET /api/tools/plans/5g", "Get 5G plans",
                    "GET /api/tools/plans/search?minPrice=X&maxPrice=Y", "Search by price",
                    "GET /api/tools/plans/recommend?dataUsageGB=X&budget=Y&needs5G=true/false", "Get recommendations"
                ),
                "products", Map.of(
                    "GET /api/tools/products", "Get all products (from FakeStore API)",
                    "GET /api/tools/products/{id}", "Get product by ID",
                    "GET /api/tools/products/categories", "Get all categories",
                    "GET /api/tools/products/category/{category}", "Get products by category",
                    "GET /api/tools/products/search?keyword=X", "Search products",
                    "GET /api/tools/products/top-rated?limit=N", "Get top rated products",
                    "GET /api/tools/products/stats", "Get catalog statistics"
                )
            )
        );
    }

    // ==================== Phone Tools ====================

    @GetMapping("/phones")
    public List<PhoneModel> getAllPhones() {
        return phoneService.getAllPhones();
    }

    @GetMapping("/phones/brand/{brand}")
    public List<PhoneModel> getPhonesByBrand(@PathVariable String brand) {
        return phoneService.getPhonesByBrand(brand);
    }

    @GetMapping("/phones/{id}")
    public PhoneModel getPhoneById(@PathVariable String id) {
        return phoneService.getPhoneById(id);
    }

    @GetMapping("/phones/search")
    public List<PhoneModel> searchPhonesByPrice(
            @RequestParam double minPrice,
            @RequestParam double maxPrice) {
        return phoneService.searchPhonesByPrice(minPrice, maxPrice);
    }

    @GetMapping("/phones/in-stock")
    public List<PhoneModel> getInStockPhones() {
        return phoneService.getInStockPhones();
    }

    // ==================== Plan Tools ====================

    @GetMapping("/plans")
    public List<MobilePlan> getAllPlans() {
        return planService.getAllPlans();
    }

    @GetMapping("/plans/category/{category}")
    public List<MobilePlan> getPlansByCategory(@PathVariable String category) {
        return planService.getPlansByCategory(category);
    }

    @GetMapping("/plans/{id}")
    public MobilePlan getPlanById(@PathVariable String id) {
        return planService.getPlanById(id);
    }

    @GetMapping("/plans/search")
    public List<MobilePlan> searchPlansByPrice(
            @RequestParam double minPrice,
            @RequestParam double maxPrice) {
        return planService.searchPlansByPrice(minPrice, maxPrice);
    }

    @GetMapping("/plans/5g")
    public List<MobilePlan> get5GPlans() {
        return planService.get5GPlans();
    }

    @GetMapping("/plans/search-by-data")
    public List<MobilePlan> searchPlansByData(@RequestParam String minDataGB) {
        return planService.searchPlansByData(minDataGB);
    }

    @GetMapping("/plans/recommend")
    public List<MobilePlan> recommendPlan(
            @RequestParam int dataUsageGB,
            @RequestParam double budget,
            @RequestParam(defaultValue = "false") boolean needs5G) {
        return planService.recommendPlan(dataUsageGB, budget, needs5G);
    }

    // ==================== Product Catalog Tools ====================

    @GetMapping("/products")
    public List<ProductDTO> getAllProducts() {
        return productCatalogService.getAllProducts();
    }

    @GetMapping("/products/{id}")
    public ProductDTO getProductById(@PathVariable Long id) {
        return productCatalogService.getProductById(id);
    }

    @GetMapping("/products/categories")
    public List<String> getCategories() {
        return productCatalogService.getCategories();
    }

    @GetMapping("/products/category/{category}")
    public List<ProductDTO> getProductsByCategory(@PathVariable String category) {
        return productCatalogService.getProductsByCategory(category);
    }

    @GetMapping("/products/search-by-price")
    public List<ProductDTO> searchByPrice(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        return productCatalogService.searchByPriceRange(minPrice, maxPrice);
    }

    @GetMapping("/products/top-rated")
    public List<ProductDTO> getTopRated(
            @RequestParam(defaultValue = "5") Integer limit) {
        return productCatalogService.getTopRatedProducts(limit);
    }

    @GetMapping("/products/search")
    public List<ProductDTO> searchProducts(@RequestParam String keyword) {
        return productCatalogService.searchProducts(keyword);
    }

    @GetMapping("/products/stats")
    public Map<String, Object> getStatistics() {
        return productCatalogService.getCatalogStatistics();
    }

    @GetMapping("/products/compare")
    public List<ProductDTO> compareProducts(@RequestParam String ids) {
        return productCatalogService.compareProducts(ids);
    }
}
