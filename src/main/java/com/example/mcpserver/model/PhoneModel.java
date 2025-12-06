package com.example.mcpserver.model;

import java.util.List;

/**
 * Phone Model record representing mobile devices available at Singtel Shop.
 */
public record PhoneModel(
        String id,
        String brand,
        String name,
        String displaySize,
        String storage,
        String camera,
        double priceWithoutContract,
        double priceWithContract,
        List<String> colors,
        boolean inStock,
        String category
) {
    public String toFormattedString() {
        return String.format(
                "%s %s - %s storage, %s display, %s camera | Price: $%.2f (with contract: $%.2f) | Colors: %s | %s",
                brand, name, storage, displaySize, camera,
                priceWithoutContract, priceWithContract,
                String.join(", ", colors),
                inStock ? "In Stock" : "Out of Stock"
        );
    }
}
