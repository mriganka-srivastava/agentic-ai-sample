package com.agentic.ai.service;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

interface Assistant {
    String chat(String message);
}

@Service
public class AIService {

    private final Assistant assistant;

    @Autowired
    public AIService(ChatLanguageModel chatModel) {
        this.assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(chatModel)
                .build();
    }

    public String processMessage(String message) {
        try {
            return assistant.chat(message);
        } catch (Exception e) {
            return "Error processing message: " + e.getMessage();
        }
    }
}

