package com.example.demo.patterns.adapter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

// GoF Adapter - Adaptee (1): OpenAI Chat Completions HTTP API'sinin ham istemcisi.
// Arayuzu uygulamaya uymaz: JSON govdesini Map olarak ister, "choices" dizisi iceren Map dondurur.
@Component
public class OpenAiChatClient {
    static final String ENDPOINT = "https://api.openai.com/v1/chat/completions";

    private final String apiKey;
    private final RestTemplate restTemplate = new RestTemplate();

    public OpenAiChatClient(@Value("${openai.api.key:${OPENAI_API_KEY:}}") String apiKey) {
        this.apiKey = apiKey;
    }

    public boolean hasApiKey() { return apiKey != null && !apiKey.isBlank(); }

    @SuppressWarnings("unchecked")
    public Map<String, Object> createChatCompletion(Map<String, Object> requestBody) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        ResponseEntity<Map> response = restTemplate.postForEntity(ENDPOINT, new HttpEntity<>(requestBody, headers), Map.class);
        return (Map<String, Object>) response.getBody();
    }
}
