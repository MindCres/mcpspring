package com.example.mcpserver.service;

import com.example.mcpserver.model.PhoneModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Phone Service providing MCP tools for querying phone models.
 */
@Service
public class PhoneService {

    private final List<PhoneModel> phones;

    public PhoneService() {
        // Initialize with sample phone inventory
        this.phones = initializePhoneInventory();
    }

    /**
     * Get all available phone models from Shop.
     */
    @Tool(name = "shop_get_all_phones",
            description = "Get all available phone models from Shop. Returns a list of all phones with their specifications, prices, and availability.")
    public List<PhoneModel> getAllPhones() {
        return phones;
    }

    /**
     * Get phones filtered by brand.
     */
    @Tool(name = "shop_get_phones_by_brand",
            description = "Get phone models filtered by brand (e.g., Apple, Samsung, Google). Returns matching phones with specifications and prices.")
    public List<PhoneModel> getPhonesByBrand(
            @ToolParam(description = "The phone brand to filter by (e.g., Apple, Samsung, Google, Xiaomi)") String brand) {
        return phones.stream()
                .filter(phone -> phone.brand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }

    /**
     * Get a specific phone by its ID.
     */
    @Tool(name = "shop_get_phone_by_id",
            description = "Get detailed information about a specific phone model by its ID.")
    public PhoneModel getPhoneById(
            @ToolParam(description = "The unique phone ID (e.g., iphone-15-pro-max, galaxy-s24-ultra)") String phoneId) {
        return phones.stream()
                .filter(phone -> phone.id().equalsIgnoreCase(phoneId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Search phones by price range.
     */
    @Tool(name = "shop_search_phones_by_price",
            description = "Search for phones within a specific price range (contract price). Returns phones sorted by price.")
    public List<PhoneModel> searchPhonesByPrice(
            @ToolParam(description = "Minimum price in SGD") double minPrice,
            @ToolParam(description = "Maximum price in SGD") double maxPrice) {
        return phones.stream()
                .filter(phone -> phone.priceWithContract() >= minPrice && phone.priceWithContract() <= maxPrice)
                .sorted((a, b) -> Double.compare(a.priceWithContract(), b.priceWithContract()))
                .collect(Collectors.toList());
    }

    /**
     * Get phones that are currently in stock.
     */
    @Tool(name = "shop_get_in_stock_phones",
            description = "Get all phone models that are currently in stock and available for purchase.")
    public List<PhoneModel> getInStockPhones() {
        return phones.stream()
                .filter(PhoneModel::inStock)
                .collect(Collectors.toList());
    }

    private List<PhoneModel> initializePhoneInventory() {
        List<PhoneModel> inventory = new ArrayList<>();

        // Apple iPhones
        inventory.add(new PhoneModel(
                "iphone-15-pro-max",
                "Apple",
                "iPhone 15 Pro Max",
                "6.7 inch",
                "256GB",
                "48MP Triple Camera",
                1899.00,
                799.00,
                List.of("Natural Titanium", "Blue Titanium", "White Titanium", "Black Titanium"),
                true,
                "flagship"
        ));

        inventory.add(new PhoneModel(
                "iphone-15-pro",
                "Apple",
                "iPhone 15 Pro",
                "6.1 inch",
                "128GB",
                "48MP Triple Camera",
                1649.00,
                549.00,
                List.of("Natural Titanium", "Blue Titanium", "White Titanium", "Black Titanium"),
                true,
                "flagship"
        ));

        inventory.add(new PhoneModel(
                "iphone-15",
                "Apple",
                "iPhone 15",
                "6.1 inch",
                "128GB",
                "48MP Dual Camera",
                1299.00,
                199.00,
                List.of("Pink", "Yellow", "Green", "Blue", "Black"),
                true,
                "premium"
        ));

        inventory.add(new PhoneModel(
                "iphone-14",
                "Apple",
                "iPhone 14",
                "6.1 inch",
                "128GB",
                "12MP Dual Camera",
                1149.00,
                0.00,
                List.of("Blue", "Purple", "Yellow", "Midnight", "Starlight"),
                true,
                "mid-range"
        ));

        // Samsung Phones
        inventory.add(new PhoneModel(
                "galaxy-s24-ultra",
                "Samsung",
                "Galaxy S24 Ultra",
                "6.8 inch",
                "256GB",
                "200MP Quad Camera",
                1898.00,
                798.00,
                List.of("Titanium Gray", "Titanium Black", "Titanium Violet", "Titanium Yellow"),
                true,
                "flagship"
        ));

        inventory.add(new PhoneModel(
                "galaxy-s24-plus",
                "Samsung",
                "Galaxy S24+",
                "6.7 inch",
                "256GB",
                "50MP Triple Camera",
                1498.00,
                398.00,
                List.of("Onyx Black", "Marble Gray", "Cobalt Violet", "Amber Yellow"),
                true,
                "flagship"
        ));

        inventory.add(new PhoneModel(
                "galaxy-s24",
                "Samsung",
                "Galaxy S24",
                "6.2 inch",
                "128GB",
                "50MP Triple Camera",
                1198.00,
                98.00,
                List.of("Onyx Black", "Marble Gray", "Cobalt Violet", "Amber Yellow"),
                true,
                "premium"
        ));

        inventory.add(new PhoneModel(
                "galaxy-z-fold5",
                "Samsung",
                "Galaxy Z Fold5",
                "7.6 inch (folded: 6.2 inch)",
                "256GB",
                "50MP Triple Camera",
                2498.00,
                1098.00,
                List.of("Phantom Black", "Cream", "Icy Blue"),
                false,
                "foldable"
        ));

        inventory.add(new PhoneModel(
                "galaxy-z-flip5",
                "Samsung",
                "Galaxy Z Flip5",
                "6.7 inch (cover: 3.4 inch)",
                "256GB",
                "12MP Dual Camera",
                1498.00,
                398.00,
                List.of("Graphite", "Cream", "Lavender", "Mint"),
                true,
                "foldable"
        ));

        // Google Phones
        inventory.add(new PhoneModel(
                "pixel-8-pro",
                "Google",
                "Pixel 8 Pro",
                "6.7 inch",
                "128GB",
                "50MP Triple Camera",
                1449.00,
                449.00,
                List.of("Obsidian", "Porcelain", "Bay"),
                true,
                "flagship"
        ));

        inventory.add(new PhoneModel(
                "pixel-8",
                "Google",
                "Pixel 8",
                "6.2 inch",
                "128GB",
                "50MP Dual Camera",
                1099.00,
                0.00,
                List.of("Obsidian", "Hazel", "Rose"),
                true,
                "premium"
        ));

        // Xiaomi Phones
        inventory.add(new PhoneModel(
                "xiaomi-14-ultra",
                "Xiaomi",
                "Xiaomi 14 Ultra",
                "6.73 inch",
                "512GB",
                "50MP Leica Quad Camera",
                1599.00,
                599.00,
                List.of("Black", "White"),
                true,
                "flagship"
        ));

        inventory.add(new PhoneModel(
                "xiaomi-14",
                "Xiaomi",
                "Xiaomi 14",
                "6.36 inch",
                "256GB",
                "50MP Leica Triple Camera",
                1099.00,
                99.00,
                List.of("Black", "White", "Green"),
                true,
                "premium"
        ));

        return inventory;
    }
}
