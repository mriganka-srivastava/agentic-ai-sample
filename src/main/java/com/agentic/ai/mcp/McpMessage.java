package com.agentic.ai.mcp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record McpMessage(
        @JsonProperty("method") String method,
        @JsonProperty("id") Long id,
        @JsonProperty("params") Object params,
        @JsonProperty("result") Object result,
        @JsonProperty("error") Object error
) {
    public McpMessage(String method, Long id, Object params) {
        this(method, id, params, null, null);
    }

    public McpMessage(String method, Long id, Object params, Object result, Object error) {
        this.method = method;
        this.id = id;
        this.params = params;
        this.result = result;
        this.error = error;
    }
}
