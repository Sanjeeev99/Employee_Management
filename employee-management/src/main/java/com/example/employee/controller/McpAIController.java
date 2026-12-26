package com.example.employee.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@RestController

@RequestMapping("/mcp-ai")
@ConditionalOnProperty(
	    name = "spring.ai.mcp.client.enabled",
	    havingValue = "true"
	)
public class McpAIController {
	
	private final ChatClient chatClient;
	private final ToolCallbackProvider toolCallbackProvider;
	
	public McpAIController(ChatClient.Builder builder, ToolCallbackProvider toolCallbackProvider) {
		this.chatClient = builder.build();
		this.toolCallbackProvider = toolCallbackProvider;
	}
	
	
	@GetMapping("/ask")
	
	public String ask(@RequestParam String question) {
		ToolCallback[] tools = toolCallbackProvider.getToolCallbacks();
		
		for(ToolCallback tool : tools) {
			System.out.println("tool name: "+ tool.getToolDefinition().name());
			
			System.out.println("tool definition: "+ tool.getToolDefinition().description());
		
			System.out.println("tool definition: "+ tool.getToolDefinition().inputSchema());	

		}
		return chatClient.prompt().user(question)
				.toolCallbacks(tools)
				.call()
				.content();
	}

}
