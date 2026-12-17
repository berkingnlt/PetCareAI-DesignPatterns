package com.example.demo.patterns.adapter;

import org.springframework.stereotype.Service;

import java.util.List;

// Adapter kalibinin istemcisi (Client): yalnizca VetAssistant arayuzunu kullanir.
// Siradaki ilk kullanilabilir saglayiciyi dener; hata olursa bir sonrakine gecer.
// Boylece OpenAI anahtari yokken veya servis cevap vermezken sohbet calismaya devam eder.
@Service
public class VetAssistantService {
    public record Reply(String reply, String provider) { }

    private final List<VetAssistant> assistants; // @Order ile sirali: OpenAI, sonra cevrimdisi rehber

    public VetAssistantService(List<VetAssistant> assistants) {
        if (assistants == null || assistants.isEmpty()) throw new IllegalArgumentException("En az bir asistan gerekli.");
        this.assistants = List.copyOf(assistants);
    }

    public Reply ask(String context, String message) {
        if (message == null || message.isBlank()) throw new IllegalArgumentException("Mesaj bos olamaz.");
        for (VetAssistant assistant : assistants) {
            if (!assistant.isAvailable()) continue;
            try {
                return new Reply(assistant.ask(context, message), assistant.providerName());
            } catch (RuntimeException e) {
                // bir sonraki saglayiciya gec
            }
        }
        return new Reply("Şu an asistan servislerine ulaşılamıyor, lütfen daha sonra tekrar deneyin.", "none");
    }
}
