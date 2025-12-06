package com.example.mcpserver.config;

import com.example.mcpserver.service.PhoneService;
import com.example.mcpserver.service.PlanService;
import com.example.mcpserver.service.ProductCatalogService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MCP Tool Configuration
 *
 * In Spring AI 1.0.0, @Tool annotated methods must be manually registered
 * using MethodToolCallbackProvider. This configuration registers all service
 * classes that contain MCP tools.
 */
@Configuration
public class McpToolConfig {

    @Bean
    public ToolCallbackProvider phoneToolCallbackProvider(PhoneService phoneService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(phoneService)
                .build();
    }

    @Bean
    public ToolCallbackProvider planToolCallbackProvider(PlanService planService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(planService)
                .build();
    }

    @Bean
    public ToolCallbackProvider productCatalogToolCallbackProvider(ProductCatalogService productCatalogService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(productCatalogService)
                .build();
    }
}
