package com.example.mcpserver.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Simple info controller for SSE mode.
 * Provides basic server information and available endpoints.
 */
@RestController
@Profile("sse")  // Only active in SSE mode
public class InfoController {

    @Value("${spring.ai.mcp.server.name:mcp-server}")
    private String serverName;

    @Value("${spring.ai.mcp.server.version:1.0.0}")
    private String serverVersion;

    @GetMapping("/")
    public Map<String, Object> info() {
        return Map.of(
                "name", serverName,
                "version", serverVersion,
                "status", "running",
                "mode", "SSE",
                "endpoints", Map.of(
                        "sse", "/sse",
                        "info", "/",
                        "health", "/health"
                ),
                "documentation", "https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html"
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "server", serverName
        );
    }
}
