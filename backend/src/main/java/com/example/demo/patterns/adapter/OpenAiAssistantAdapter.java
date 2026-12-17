package com.example.demo.patterns.adapter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// GoF Adapter - Adapter (1): VetAssistant arayuzunu OpenAiChatClient'in ham JSON API'sine cevirir.
// Istek: (context, message) -> {"model", "messages":[system,user]}
// Cevap:  {"choices":[{"message":{"content":...}}]} -> String
@Component
@Order(1)
public class OpenAiAssistantAdapter implements VetAssistant {
    static final String MODEL = "gpt-4o-mini";
    private final OpenAiChatClient client;

    public OpenAiAssistantAdapter(OpenAiChatClient client) { this.client = client; }

    @Override public String providerName() { return "openai"; }
    @Override public boolean isAvailable() { return client.hasApiKey(); }

    @Override
    @SuppressWarnings("unchecked")
    public String ask(String context, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", MODEL);
        body.put("messages", List.of(
                Map.of("role", "system", "content", context == null ? "" : context),
                Map.of("role", "user", "content", message)));

        Map<String, Object> response = client.createChatCompletion(body);
        if (response == null || !(response.get("choices") instanceof List<?> choices) || choices.isEmpty()) {
            throw new IllegalStateException("OpenAI bos cevap dondurdu.");
        }
        Map<String, Object> first = (Map<String, Object>) choices.get(0);
        Map<String, Object> msg = (Map<String, Object>) first.get("message");
        Object content = msg == null ? null : msg.get("content");
        if (!(content instanceof String text) || text.isBlank()) {
            throw new IllegalStateException("OpenAI cevabinda metin yok.");
        }
        return text;
    }
}
