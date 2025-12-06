package com.example.mcpserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application for MCP Server
 *
 * This application exposes Shop MCP tools:
 * 1. Phone Service - Get phone models, search by brand/price (mock data)
 * 2. Plan Service - Get mobile plans, search by category/price/data (mock data)
 * 3. Product Catalog Service - Real microservice fetching from external API
 *
 * Tools are automatically discovered from @Tool annotated methods in @Service classes
 * by the Spring AI MCP Server auto-configuration.
 */
@SpringBootApplication
public class McpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
    }
}
