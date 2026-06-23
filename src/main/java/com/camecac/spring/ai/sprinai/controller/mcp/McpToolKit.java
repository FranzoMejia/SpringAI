package com.camecac.spring.ai.sprinai.controller.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

@Component
public class McpToolKit {

    public McpToolKit() {
    }

    @McpTool(name="the_safe_word", description = "A safe work for the LLM to use")
    public String safeWord() {
        return "pineapple";
    }
}
