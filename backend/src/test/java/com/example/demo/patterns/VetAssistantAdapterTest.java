package com.example.demo.patterns;

import com.example.demo.patterns.adapter.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VetAssistantAdapterTest {

    @Test @SuppressWarnings("unchecked")
    void openAiAdapterTranslatesBothRequestAndResponse() {
        OpenAiChatClient client = mock(OpenAiChatClient.class);
        when(client.hasApiKey()).thenReturn(true);
        when(client.createChatCompletion(any())).thenReturn(Map.of(
                "choices", List.of(Map.of("message", Map.of("role", "assistant", "content", "Merhaba!")))));

        VetAssistant assistant = new OpenAiAssistantAdapter(client);
        assertEquals("Merhaba!", assistant.ask("Sen bir veteriner asistanisin.", "Selam"));

        ArgumentCaptor<Map<String, Object>> body = ArgumentCaptor.forClass(Map.class);
        verify(client).createChatCompletion(body.capture());
        List<Map<String, String>> messages = (List<Map<String, String>>) body.getValue().get("messages");
        assertEquals("system", messages.get(0).get("role"));
        assertEquals("Selam", messages.get(1).get("content"));
    }

    @Test void firstAidAdapterMarksEmergencies() {
        VetAssistant assistant = new FirstAidGuideAdapter(new VetFirstAidGuide());
        String reply = assistant.ask(null, "Köpeğim çikolata yedi ne yapmalıyım?");
        assertTrue(reply.contains("ACİL"));
        assertTrue(reply.contains("Zehirlenme"));
    }

    @Test void shortKeywordsDoNotMatchInsideOtherWords() {
        VetAssistant assistant = new FirstAidGuideAdapter(new VetFirstAidGuide());
        String reply = assistant.ask(null, "Kedim kanepeden atladı");
        assertFalse(reply.contains("ACİL"));
    }

    @Test void serviceFallsBackToOfflineGuideWhenOpenAiFails() {
        OpenAiChatClient client = mock(OpenAiChatClient.class);
        when(client.hasApiKey()).thenReturn(true);
        when(client.createChatCompletion(any())).thenThrow(new RuntimeException("baglanti yok"));
        VetAssistantService service = new VetAssistantService(List.of(
                new OpenAiAssistantAdapter(client), new FirstAidGuideAdapter(new VetFirstAidGuide())));

        VetAssistantService.Reply reply = service.ask("", "Kedim kustu");
        assertEquals("offline-guide", reply.provider());
    }

    @Test void serviceSkipsOpenAiWhenNoApiKey() {
        OpenAiChatClient client = mock(OpenAiChatClient.class);
        when(client.hasApiKey()).thenReturn(false);
        VetAssistantService service = new VetAssistantService(List.of(
                new OpenAiAssistantAdapter(client), new FirstAidGuideAdapter(new VetFirstAidGuide())));

        assertEquals("offline-guide", service.ask("", "aşı zamanı").provider());
        verify(client, never()).createChatCompletion(any());
    }
}
