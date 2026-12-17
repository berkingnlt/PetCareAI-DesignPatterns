package com.example.demo.controller;

import com.example.demo.patterns.adapter.VetAssistantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// Sohbet istekleri artik dogrudan OpenAI'a degil, VetAssistant (Adapter Target) arayuzune gider.
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {
    private final VetAssistantService assistantService;

    public ChatController(VetAssistantService assistantService) { this.assistantService = assistantService; }

    @PostMapping
    public ResponseEntity<Map<String, String>> askAI(@RequestBody Map<String, String> payload) {
        VetAssistantService.Reply reply = assistantService.ask(payload.get("context"), payload.get("message"));
        return ResponseEntity.ok(Map.of("reply", reply.reply(), "provider", reply.provider()));
    }
}
