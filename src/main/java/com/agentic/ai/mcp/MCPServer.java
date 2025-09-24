package com.agentic.ai.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MCPServer extends TextWebSocketHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final AtomicLong requestId = new AtomicLong(0);

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.put(session.getId(), session);
        System.out.println("MCP client connected: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode request = objectMapper.readTree(message.getPayload());
        String method = request.has("method") ? request.get("method").asText() : "";

        switch (method) {
            case "initialize":
                handleInitialize(session, request);
                break;
            case "tools/list":
                handleToolsList(session, request);
                break;
            case "tools/call":
                handleToolCall(session, request);
                break;
            case "prompts/list":
                handlePromptsList(session, request);
                break;
            case "resources/list":
                handleResourcesList(session, request);
                break;
            default:
                if (request.has("id")) {
                    handleUnknownMethod(session, request);
                }
                break;
        }
    }

    private void handleInitialize(WebSocketSession session, JsonNode request) throws IOException {
        Map<String, Object> result = Map.of(
                "protocolVersion", "2024-11-05",
                "capabilities", Map.of(
                        "tools", Map.of(),
                        "prompts", Map.of(),
                        "resources", Map.of()
                ),
                "serverInfo", Map.of(
                        "name", "spring-boot-mcp-server",
                        "version", "1.0.0"
                )
        );

        McpMessage response = new McpMessage(null, request.get("id").asLong(), result);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    private void handleToolsList(WebSocketSession session, JsonNode request) throws IOException {
        McpMessage response = new McpMessage(
                null,
                request.get("id").asLong(),
                Map.of("tools", java.util.List.of(
                        Map.of(
                                "name", "calculator",
                                "description", "Perform basic mathematical calculations",
                                "inputSchema", Map.of(
                                        "type", "object",
                                        "properties", Map.of(
                                                "expression", Map.of(
                                                        "type", "string",
                                                        "description", "Mathematical expression to evaluate"
                                                )
                                        ),
                                        "required", java.util.List.of("expression")
                                )
                        ),
                        Map.of(
                                "name", "weather",
                                "description", "Get current weather information",
                                "inputSchema", Map.of(
                                        "type", "object",
                                        "properties", Map.of(
                                                "location", Map.of(
                                                        "type", "string",
                                                        "description", "City name or location"
                                                )
                                        ),
                                        "required", java.util.List.of("location")
                                )
                        ),
                        Map.of(
                                "name", "time",
                                "description", "Get current time",
                                "inputSchema", Map.of(
                                        "type", "object",
                                        "properties", Map.of()
                                )
                        )
                ))
        );

        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    private void handleToolCall(WebSocketSession session, JsonNode request) throws IOException {
        JsonNode params = request.get("params");
        String toolName = params.get("name").asText();
        JsonNode arguments = params.get("arguments");

        String result = switch (toolName) {
            case "calculator" -> handleCalculator(arguments);
            case "weather" -> handleWeather(arguments);
            case "time" -> handleTime();
            default -> "Unknown tool: " + toolName;
        };

        McpMessage response = new McpMessage(
                null,
                request.get("id").asLong(),
                Map.of(
                        "content", java.util.List.of(
                                Map.of(
                                        "type", "text",
                                        "text", result
                                )
                        ),
                        "isError", false
                )
        );

        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    private String handleCalculator(JsonNode arguments) {
        try {
            String expression = arguments.get("expression").asText();
            return "Result: " + evaluateExpression(expression);
        } catch (Exception e) {
            return "Error calculating: " + e.getMessage();
        }
    }

    private String handleWeather(JsonNode arguments) {
        String location = arguments.get("location").asText();
        // Mock weather data
        String[] conditions = {"Sunny", "Cloudy", "Rainy", "Snowy", "Foggy"};
        int temp = (int) (Math.random() * 30) + 5; // 5-35°C
        String condition = conditions[(int) (Math.random() * conditions.length)];
        return String.format("Weather in %s: %d°C, %s", location, temp, condition);
    }

    private String handleTime() {
        return "Current time: " + new java.util.Date().toString();
    }

    private String evaluateExpression(String expression) {
        try {
            // Simple math evaluation
            expression = expression.replaceAll("\\s", "");
            if (expression.contains("+")) {
                String[] parts = expression.split("\\+", 2);
                return String.valueOf(Double.parseDouble(parts[0]) + Double.parseDouble(parts[1]));
            } else if (expression.contains("-") && !expression.startsWith("-")) {
                String[] parts = expression.split("-", 2);
                return String.valueOf(Double.parseDouble(parts[0]) - Double.parseDouble(parts[1]));
            } else if (expression.contains("*")) {
                String[] parts = expression.split("\\*", 2);
                return String.valueOf(Double.parseDouble(parts[0]) * Double.parseDouble(parts[1]));
            } else if (expression.contains("/")) {
                String[] parts = expression.split("/", 2);
                return String.valueOf(Double.parseDouble(parts[0]) / Double.parseDouble(parts[1]));
            }
            return String.valueOf(Double.parseDouble(expression));
        } catch (Exception e) {
            return "Invalid expression";
        }
    }

    private void handlePromptsList(WebSocketSession session, JsonNode request) throws IOException {
        McpMessage response = new McpMessage(
                null,
                request.get("id").asLong(),
                Map.of("prompts", java.util.List.of())
        );

        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    private void handleResourcesList(WebSocketSession session, JsonNode request) throws IOException {
        McpMessage response = new McpMessage(
                null,
                request.get("id").asLong(),
                Map.of("resources", java.util.List.of())
        );

        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    private void handleUnknownMethod(WebSocketSession session, JsonNode request) throws IOException {
        McpMessage response = new McpMessage(
                "error",
                request.get("id").asLong(),
                Map.of(
                        "code", -32601,
                        "message", "Method not found"
                )
        );

        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) throws Exception {
        sessions.remove(session.getId());
        System.out.println("MCP client disconnected: " + session.getId());
    }
}
