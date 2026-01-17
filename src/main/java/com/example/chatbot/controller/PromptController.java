package com.example.chatbot.controller;

import com.example.chatbot.entity.Prompt;
import com.example.chatbot.service.PromptService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects/{projectId}/prompts")
public class PromptController {

    private final PromptService promptService;

    public PromptController(PromptService promptService) {
        this.promptService = promptService;
    }

    public static class CreatePromptRequest {
        @NotBlank(message = "Prompt name cannot be empty")
        public String name;

        @NotBlank(message = "Prompt content cannot be empty")
        public String content;
    }

    @PostMapping("/create")
    public ResponseEntity<Prompt> createPrompt(Authentication authentication, @PathVariable Long projectId,
            @Valid @RequestBody CreatePromptRequest request) {

        Long userId = getUserId(authentication);

        Prompt created = promptService.createPrompt(
                userId,
                projectId,
                request.name.trim(),
                request.content.trim()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<Prompt>> getAllPrompts(Authentication authentication, @PathVariable Long projectId) {

        Long userId = getUserId(authentication);
        return ResponseEntity.ok(promptService.getPromptsByProjectId(userId, projectId));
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