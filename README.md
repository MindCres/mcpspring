# Spring Boot MCP Server - Complete Guide

A production-ready **Spring Boot MCP (Model Context Protocol) Server** that exposes business services as tools for AI/LLM integration.

---

## Table of Contents

1. [What is MCP?](#what-is-mcp)
2. [Quick Start (5 Minutes)](#quick-start-5-minutes)
3. [Project Overview](#project-overview)
4. [Prerequisites](#prerequisites)
5. [Installation & Setup](#installation--setup)
6. [Running the Server](#running-the-server)
7. [Testing Your Server](#testing-your-server)
8. [Understanding the Code](#understanding-the-code)
9. [Adding Your Own Service (Step-by-Step)](#adding-your-own-service-step-by-step)
10. [Connecting to Real APIs](#connecting-to-real-apis)
11. [REST API (For Non-MCP Clients)](#rest-api-for-non-mcp-clients)
12. [Connecting to LLMs](#connecting-to-llms)
13. [Configuration Reference](#configuration-reference)
14. [Troubleshooting](#troubleshooting)
15. [Resources](#resources)

---

## What is MCP?

**Model Context Protocol (MCP)** is an open standard by Anthropic that lets AI models (like Claude, ChatGPT) call your backend services as "tools".

### Before MCP:
```
User: "What phones do you have?"
AI: "I don't have access to your inventory system."
```

### After MCP:
```
User: "What phones do you have?"
AI: [Calls your shop_get_all_phones tool]
AI: "We have iPhone 15 Pro Max ($799), Galaxy S24 Ultra ($798)..."
```

### How It Works:
```
┌─────────────────┐     MCP Protocol      ┌─────────────────────┐
│   AI/LLM        │◄────────────────────► │  Your Spring Boot   │
│   (Claude)      │    (JSON-RPC)         │  MCP Server         │
└─────────────────┘                       └──────────┬──────────┘
                                                     │
                                          ┌──────────▼──────────┐
                                          │   Your Services     │
                                          │  - PhoneService     │
                                          │  - PlanService      │
                                          │  - External APIs    │
                                          └─────────────────────┘
```

---

## Quick Start (5 Minutes)

### Step 1: Clone & Build
```bash
git clone <repository-url>
cd MCPSanthi
mvn clean package -DskipTests
```

### Step 2: Run the Server
```bash
# SSE Mode (HTTP-based, recommended for testing)
mvn spring-boot:run -Dspring-boot.run.profiles=sse
```

### Step 3: Test It
Open a new terminal:
```bash
# Check server is running
curl http://localhost:8080/

# Test SSE endpoint
curl http://localhost:8080/sse

# Test REST API
curl http://localhost:8080/api/tools/phones
```

### Step 4: Use MCP Inspector (Visual Testing)
```bash
npx @modelcontextprotocol/inspector --url http://localhost:8080/sse
```
Open http://localhost:6274 in your browser to see all tools and test them!

---

## Project Overview

This project includes **3 example services** with **17 MCP tools**:

| Service | Type | Tools | Description |
|---------|------|-------|-------------|
| **PhoneService** | Mock Data | 5 | Phone inventory (Apple, Samsung, etc.) |
| **PlanService** | Mock Data | 7 | Mobile plans (5G, SIM Only, etc.) |
| **ProductCatalogService** | Real API | 5 | Fetches from FakeStore API |

### Project Structure
```
MCPSanthi/
├── pom.xml                              # Maven dependencies
├── README.md                            # This file
│
└── src/main/
    ├── java/com/example/mcpserver/
    │   ├── McpServerApplication.java    # Main entry point
    │   │
    │   ├── config/
    │   │   ├── McpToolConfig.java       # ⭐ IMPORTANT: Tool registration
    │   │   └── CacheConfig.java         # Cache settings
    │   │
    │   ├── service/                     # ⭐ YOUR TOOLS GO HERE
    │   │   ├── PhoneService.java        # Example: Mock data service
    │   │   ├── PlanService.java         # Example: Mock data service
    │   │   └── ProductCatalogService.java # Example: Real API service
    │   │
    │   ├── client/
    │   │   └── ProductApiClient.java    # REST client for external APIs
    │   │
    │   ├── controller/
    │   │   ├── InfoController.java      # Health check endpoints
    │   │   └── ToolRestController.java  # REST API wrapper
    │   │
    │   ├── model/                       # Data models
    │   │   ├── PhoneModel.java
    │   │   └── MobilePlan.java
    │   │
    │   ├── dto/                         # Data Transfer Objects
    │   │   ├── ProductDTO.java
    │   │   └── RatingDTO.java
    │   │
    │   └── exception/
    │       └── ApiException.java        # Custom exceptions
    │
    └── resources/
        ├── application.properties       # STDIO mode config
        └── application-sse.properties   # SSE mode config
```

---

## Prerequisites

Before you start, ensure you have:

| Requirement | Version | Check Command |
|-------------|---------|---------------|
| Java JDK | 17+ | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| Node.js | 18+ (for MCP Inspector) | `node -version` |

### Installing Prerequisites

**macOS:**
```bash
# Install Java 17
brew install openjdk@17

# Install Maven
brew install maven

# Install Node.js
brew install node
```

**Windows:**
- Download JDK 17 from [Adoptium](https://adoptium.net/)
- Download Maven from [Apache Maven](https://maven.apache.org/download.cgi)
- Download Node.js from [nodejs.org](https://nodejs.org/)

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install openjdk-17-jdk maven nodejs npm
```

---

## Installation & Setup

### Step 1: Clone the Repository
```bash
git clone <repository-url>
cd MCPSanthi
```

### Step 2: Understand the Dependencies (pom.xml)

The key dependency is **Spring AI MCP Server Starter**:

```xml
<!-- This enables MCP protocol support -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
</dependency>
```

All dependencies are managed by Spring AI BOM (Bill of Materials):
```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>1.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### Step 3: Build the Project
```bash
# Full build with tests
mvn clean package

# Quick build (skip tests)
mvn clean package -DskipTests
```

**Expected output:**
```
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

The JAR file will be at: `target/mcp-server-poc-0.0.1-SNAPSHOT.jar`

---

## Running the Server

### Option 1: SSE Mode (Recommended for Testing)

SSE (Server-Sent Events) mode runs as an HTTP server. Use this when:
- You don't have Claude Desktop
- You want to test via browser/curl
- You're integrating with HTTP-based clients

```bash
# Using Maven
mvn spring-boot:run -Dspring-boot.run.profiles=sse

# Using JAR
java -jar target/mcp-server-poc-0.0.1-SNAPSHOT.jar --spring.profiles.active=sse
```

**Server starts at:** http://localhost:8080

### Option 2: STDIO Mode (For Claude Desktop)

STDIO mode communicates via standard input/output. Use this when:
- Connecting to Claude Desktop
- Using MCP clients that expect STDIO transport

```bash
java -jar target/mcp-server-poc-0.0.1-SNAPSHOT.jar
```

---

## Testing Your Server

### 1. Basic Health Check
```bash
curl http://localhost:8080/
# Returns: {"name":"shop-mcp-server","status":"running",...}

curl http://localhost:8080/health
# Returns: {"status":"UP"}
```

### 2. Test SSE Endpoint
```bash
curl -N http://localhost:8080/sse
# Returns:
# id:abc123-def456...
# event:endpoint
# data:/mcp/message?sessionId=abc123-def456...
```

### 3. Test REST API
```bash
# Get all phones
curl http://localhost:8080/api/tools/phones

# Get Apple phones
curl http://localhost:8080/api/tools/phones/brand/Apple

# Get 5G plans
curl http://localhost:8080/api/tools/plans/5g

# Get products from external API
curl http://localhost:8080/api/tools/products
```

### 4. MCP Inspector (Best for Visual Testing)

```bash
npx @modelcontextprotocol/inspector --url http://localhost:8080/sse
```

1. Open http://localhost:6274 in your browser
2. Click "Connect"
3. Go to "Tools" tab - you'll see all 17 tools
4. Click any tool to test it!

---

## Understanding the Code

### How to Create an MCP Tool

An MCP tool is just a Java method with `@Tool` annotation:

```java
@Service
public class PhoneService {

    @Tool(name = "shop_get_phones_by_brand",
          description = "Get phone models filtered by brand")
    public List<PhoneModel> getPhonesByBrand(
            @ToolParam(description = "Brand name: Apple, Samsung, Google, Xiaomi")
            String brand) {

        // Your business logic here
        return phones.stream()
                .filter(phone -> phone.brand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }
}
```

**Key annotations:**
- `@Tool(name, description)` - Marks method as MCP tool
- `@ToolParam(description)` - Describes each parameter for the AI

### Registering Tools (IMPORTANT!)

In Spring AI 1.0.0, you MUST register tools in `McpToolConfig.java`:

```java
@Configuration
public class McpToolConfig {

    @Bean
    public ToolCallbackProvider phoneToolCallbackProvider(PhoneService phoneService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(phoneService)
                .build();
    }

    // Add similar beans for each service...
}
```

**Why?** Spring AI 1.0.0 doesn't auto-discover `@Tool` methods. You must register each service explicitly.

---

## Adding Your Own Service (Step-by-Step)

Let's add a new **OrderService** as an example:

### Step 1: Create the Data Model

Create `src/main/java/com/example/mcpserver/model/Order.java`:

```java
package com.example.mcpserver.model;

import java.time.LocalDateTime;

public record Order(
    String orderId,
    String customerName,
    String phoneId,
    String planId,
    double totalPrice,
    String status,
    LocalDateTime createdAt
) {}
```

### Step 2: Create the Service with @Tool Methods

Create `src/main/java/com/example/mcpserver/service/OrderService.java`:

```java
package com.example.mcpserver.service;

import com.example.mcpserver.model.Order;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {

    private final Map<String, Order> orders = new HashMap<>();

    @Tool(name = "order_create",
          description = "Create a new order for a phone and plan combination")
    public Order createOrder(
            @ToolParam(description = "Customer's full name") String customerName,
            @ToolParam(description = "Phone ID (e.g., iphone-15-pro)") String phoneId,
            @ToolParam(description = "Plan ID (e.g., combo-plus-98)") String planId,
            @ToolParam(description = "Total price in SGD") double totalPrice) {

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Order order = new Order(orderId, customerName, phoneId, planId,
                               totalPrice, "PENDING", LocalDateTime.now());
        orders.put(orderId, order);
        return order;
    }

    @Tool(name = "order_get_by_id",
          description = "Get order details by order ID")
    public Order getOrderById(
            @ToolParam(description = "Order ID (e.g., ORD-ABC12345)") String orderId) {
        return orders.get(orderId);
    }

    @Tool(name = "order_list_all",
          description = "Get all orders")
    public List<Order> getAllOrders() {
        return new ArrayList<>(orders.values());
    }

    @Tool(name = "order_update_status",
          description = "Update order status")
    public Order updateOrderStatus(
            @ToolParam(description = "Order ID") String orderId,
            @ToolParam(description = "New status: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED") String status) {

        Order existing = orders.get(orderId);
        if (existing == null) return null;

        Order updated = new Order(existing.orderId(), existing.customerName(),
                                  existing.phoneId(), existing.planId(),
                                  existing.totalPrice(), status, existing.createdAt());
        orders.put(orderId, updated);
        return updated;
    }
}
```

### Step 3: Register the Service in McpToolConfig

Edit `src/main/java/com/example/mcpserver/config/McpToolConfig.java`:

```java
@Configuration
public class McpToolConfig {

    // ... existing beans ...

    @Bean
    public ToolCallbackProvider orderToolCallbackProvider(OrderService orderService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(orderService)
                .build();
    }
}
```

### Step 4: (Optional) Add REST Endpoints

Edit `src/main/java/com/example/mcpserver/controller/ToolRestController.java`:

```java
// Add to existing controller

@Autowired
private OrderService orderService;

@PostMapping("/orders")
public Order createOrder(@RequestBody Map<String, Object> request) {
    return orderService.createOrder(
        (String) request.get("customerName"),
        (String) request.get("phoneId"),
        (String) request.get("planId"),
        ((Number) request.get("totalPrice")).doubleValue()
    );
}

@GetMapping("/orders")
public List<Order> getAllOrders() {
    return orderService.getAllOrders();
}

@GetMapping("/orders/{id}")
public Order getOrderById(@PathVariable String id) {
    return orderService.getOrderById(id);
}
```

### Step 5: Rebuild and Test

```bash
# Rebuild
mvn clean package -DskipTests

# Run
mvn spring-boot:run -Dspring-boot.run.profiles=sse

# Test with MCP Inspector
npx @modelcontextprotocol/inspector --url http://localhost:8080/sse
```

Your new tools will appear: `order_create`, `order_get_by_id`, `order_list_all`, `order_update_status`

---

## Connecting to Real APIs

The `ProductCatalogService` shows how to connect to external APIs:

### 1. Create an API Client

```java
@Component
public class ProductApiClient {

    private final WebClient webClient;

    public ProductApiClient(@Value("${api.product.base-url}") String baseUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Cacheable(value = "products", key = "'all'")
    public List<ProductDTO> getAllProducts() {
        return webClient.get()
                .uri("/products")
                .retrieve()
                .bodyToFlux(ProductDTO.class)
                .collectList()
                .timeout(Duration.ofSeconds(10))
                .block();
    }
}
```

### 2. Configure in application.properties

```properties
api.product.base-url=https://fakestoreapi.com
api.product.timeout-seconds=10
```

### 3. Use in Your Service

```java
@Service
public class ProductCatalogService {

    private final ProductApiClient apiClient;

    @Tool(name = "catalog_get_all_products",
          description = "Get all products from catalog")
    public List<ProductDTO> getAllProducts() {
        return apiClient.getAllProducts();
    }
}
```

---

## REST API (For Non-MCP Clients)

All tools are also available via REST API at `/api/tools/`:

### API Index
```
GET http://localhost:8080/api/tools
```

### Phone Endpoints
```
GET /api/tools/phones                    # All phones
GET /api/tools/phones/brand/{brand}      # By brand
GET /api/tools/phones/{id}               # By ID
GET /api/tools/phones/search?minPrice=0&maxPrice=500
GET /api/tools/phones/in-stock
```

### Plan Endpoints
```
GET /api/tools/plans                     # All plans
GET /api/tools/plans/category/{category} # By category
GET /api/tools/plans/5g                  # 5G only
GET /api/tools/plans/recommend?dataUsageGB=50&budget=100&needs5G=true
```

### Product Endpoints
```
GET /api/tools/products                  # All products
GET /api/tools/products/{id}             # By ID
GET /api/tools/products/categories       # List categories
GET /api/tools/products/search?keyword=jacket
GET /api/tools/products/stats            # Statistics
```

---

## Connecting to LLMs

### Claude Desktop

1. Build the JAR:
   ```bash
   mvn clean package -DskipTests
   ```

2. Edit Claude config file:

   **macOS:** `~/Library/Application Support/Claude/claude_desktop_config.json`
   **Windows:** `%APPDATA%\Claude\claude_desktop_config.json`

   ```json
   {
     "mcpServers": {
       "shop-service": {
         "command": "java",
         "args": [
           "-jar",
           "/full/path/to/MCPSanthi/target/mcp-server-poc-0.0.1-SNAPSHOT.jar"
         ]
       }
     }
   }
   ```

3. Restart Claude Desktop

4. Test: Ask Claude "What phones are available?"

### ChatGPT / OpenAI (via Function Calling)

Use the REST API with OpenAI function calling:

```python
import openai
import requests

# Define tools as OpenAI functions
tools = [{
    "type": "function",
    "function": {
        "name": "get_phones_by_brand",
        "description": "Get phones filtered by brand",
        "parameters": {
            "type": "object",
            "properties": {
                "brand": {"type": "string", "enum": ["Apple", "Samsung", "Google"]}
            },
            "required": ["brand"]
        }
    }
}]

# When GPT calls the function, forward to your REST API
def call_tool(name, args):
    if name == "get_phones_by_brand":
        response = requests.get(f"http://localhost:8080/api/tools/phones/brand/{args['brand']}")
        return response.json()

# Use with OpenAI
response = openai.chat.completions.create(
    model="gpt-4",
    messages=[{"role": "user", "content": "Show me Apple phones"}],
    tools=tools
)
```

---

## Configuration Reference

### application.properties (STDIO Mode)
```properties
spring.main.web-application-type=none
spring.ai.mcp.server.name=shop-mcp-server
spring.ai.mcp.server.version=1.0.0
spring.ai.mcp.server.stdio=true
```

### application-sse.properties (SSE Mode)
```properties
spring.main.web-application-type=servlet
spring.ai.mcp.server.name=shop-mcp-server
spring.ai.mcp.server.version=1.0.0
spring.ai.mcp.server.stdio=false
spring.ai.mcp.server.type=SYNC
server.port=8080

# External API
api.product.base-url=https://fakestoreapi.com
api.product.timeout-seconds=10

# Caching
spring.cache.type=caffeine
spring.cache.caffeine.spec=maximumSize=100,expireAfterWrite=5m

# Logging (set to DEBUG for troubleshooting)
logging.level.com.example.mcpserver=DEBUG
logging.level.org.springframework.ai.mcp=DEBUG
```

---

## Troubleshooting

### Build Fails

**Problem:** Maven build fails
```bash
# Check Java version
java -version  # Should be 17+

# Clear Maven cache and rebuild
mvn clean install -U
```

### Server Won't Start

**Problem:** Port 8080 already in use
```bash
# Find and kill process on port 8080
lsof -ti:8080 | xargs kill -9

# Or use a different port
mvn spring-boot:run -Dspring-boot.run.profiles=sse -Dserver.port=9090
```

### SSE Endpoint Returns 404

**Problem:** Tools not registered

**Solution:** Ensure your service is registered in `McpToolConfig.java`:
```java
@Bean
public ToolCallbackProvider myServiceToolCallbackProvider(MyService myService) {
    return MethodToolCallbackProvider.builder()
            .toolObjects(myService)
            .build();
}
```

### MCP Inspector Can't Connect

**Problem:** Connection refused

**Solution:**
1. Ensure server is running: `curl http://localhost:8080/health`
2. Check the SSE endpoint: `curl http://localhost:8080/sse`
3. Try with explicit URL: `npx @modelcontextprotocol/inspector --url http://127.0.0.1:8080/sse`

### Tools Not Appearing

**Problem:** Tools defined but not visible

**Checklist:**
- [ ] Method has `@Tool` annotation
- [ ] Class has `@Service` annotation
- [ ] Service is registered in `McpToolConfig.java`
- [ ] Server was restarted after changes

---

## Resources

### Official Documentation
- [Model Context Protocol](https://modelcontextprotocol.io/) - MCP specification
- [Spring AI MCP](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html) - Spring AI docs
- [MCP Java SDK](https://github.com/modelcontextprotocol/java-sdk) - Java SDK

### Tools
- [MCP Inspector](https://github.com/modelcontextprotocol/inspector) - Visual testing tool
- [MCP Inspector npm](https://www.npmjs.com/package/@modelcontextprotocol/inspector) - npm package

### Examples
- [Spring AI Samples](https://github.com/spring-projects/spring-ai/tree/main/spring-ai-samples) - Official samples
- [FakeStore API](https://fakestoreapi.com/) - Free API for testing

---

## License

MIT License - Feel free to use and modify for your projects.

---

## Questions?

If you have questions or issues:
1. Check the [Troubleshooting](#troubleshooting) section
2. Review the [MCP Documentation](https://modelcontextprotocol.io/)
3. Open an issue in this repository
