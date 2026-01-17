package com.example.chatbot.controller;

import com.example.chatbot.service.ChatService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/projects/{projectId}")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    public static class ChatRequest {
        public String message;
    }

    @PostMapping("/chat")
    public Map<String, Object> chat(
            Authentication authentication,
            @PathVariable Long projectId,
            @RequestBody(required = false) ChatRequest request
    ) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new IllegalArgumentException("Not authenticated");
        }

        if (!(authentication.getPrincipal() instanceof Long userId)) {
            throw new IllegalArgumentException("Invalid authentication principal");
        }

        if (request == null || request.message == null || request.message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message is required");
        }

        String reply = chatService.chat(userId, projectId, request.message.trim());
        return Map.of("reply", reply);
    }
}