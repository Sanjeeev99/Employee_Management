package com.example.employee.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.modelcontextprotocol.client.McpSyncClient;

import java.util.Map;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.ai.mcp.client.common.autoconfigure
.properties.McpStreamableHttpClientProperties;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@RestController
@RequestMapping("/mcp-test")
@ConditionalOnProperty(
	    name = "spring.ai.mcp.client.enabled",
	    havingValue = "true"
	)
public class McpTestController {
	
    private final List<McpSyncClient> mcpClients;

    public McpTestController(
            @Qualifier("mcpSyncClients")
            List<McpSyncClient> mcpClients,
            McpStreamableHttpClientProperties properties,
            Environment env) {

        this.mcpClients = mcpClients;

        System.out.println("URL: " + env.getProperty(
            "spring.ai.mcp.client.streamable-http.connections.server1.url"));

        System.out.println("Endpoint: " + env.getProperty(
            "spring.ai.mcp.client.streamable-http.connections.server1.endpoint"));

        System.out.println("Connections: "
            + properties.getConnections());

        System.out.println("Client count: "
            + mcpClients.size());
    }

    @GetMapping("/tools")
    public Object listTools() {
    	
        return mcpClients.get(0).listTools();
    }
    
    @GetMapping("/greet")
    public Object greetEmployee() {
    	System.out.println("count: "+mcpClients.size());
        CallToolRequest request = new CallToolRequest(
            "greetEmployee",
            Map.of("name", "Sanjeev")
        );

        return mcpClients.get(0).callTool(request);
    }
}