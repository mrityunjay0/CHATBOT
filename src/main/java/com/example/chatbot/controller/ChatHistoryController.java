package com.example.chatbot.controller;

import com.example.chatbot.entity.ChatMessage;
import com.example.chatbot.repository.ChatMessageRepository;
import com.example.chatbot.repository.ProjectRepository;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/projects/{projectId}")
public class ChatHistoryController {

    private final ChatMessageRepository chatMessageRepository;
    private final ProjectRepository projectRepository;

    public ChatHistoryController(ChatMessageRepository chatMessageRepository, ProjectRepository projectRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.projectRepository = projectRepository;
    }

    @GetMapping("/history")
    public List<ChatMessage> history(Authentication auth, @PathVariable Long projectId) {

        Long userId = getUserId(auth);

        projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        return chatMessageRepository.findByProjectIdAndUserIdOrderByCreatedAtAsc(projectId, userId);
    }

    @DeleteMapping("/delete")
    @Transactional
    public Map<String, Object> clear(Authentication auth, @PathVariable Long projectId) {

        Long userId = getUserId(auth);

        projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        long count = chatMessageRepository.countByProjectIdAndUserId(projectId, userId);
        if (count == 0) {
            return Map.of(
                    "deleted", 0,
                    "message", "No chat history found for this project"
            );
        }

        long deleted = chatMessageRepository.deleteByProjectIdAndUserId(projectId, userId);

        return Map.of(
                "deleted", deleted,
                "message", "Chat history cleared"
        );
    }

    private Long getUserId(Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            throw new InsufficientAuthenticationException("Unauthorized");
        }
        Object principal = auth.getPrincipal();
        if (!(principal instanceof Long userId)) {
            throw new InsufficientAuthenticationException("Unauthorized");
        }
        return userId;
    }
}