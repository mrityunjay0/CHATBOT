package com.example.chatbot.service;

import com.example.chatbot.entity.Prompt;
import com.example.chatbot.repository.ProjectRepository;
import com.example.chatbot.repository.PromptRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PromptService {

    private final PromptRepository promptRepository;
    private final ProjectRepository projectRepository;

    public PromptService(PromptRepository promptRepository, ProjectRepository projectRepository) {
        this.promptRepository = promptRepository;
        this.projectRepository = projectRepository;
    }

    public Prompt createPrompt(Long userId, Long projectId, String name, String content) {

        if (userId == null) {
            throw new IllegalArgumentException("Not authenticated");
        }
        if (projectId == null) {
            throw new IllegalArgumentException("Project id is required");
        }

        projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        String normalizedName = normalizeOneLine(name);
        if (normalizedName.isEmpty()) {
            throw new IllegalArgumentException("Prompt name cannot be empty");
        }

        String normalizedContent = normalizeContent(content);
        if (normalizedContent.isEmpty()) {
            throw new IllegalArgumentException("Prompt content cannot be empty");
        }

        if (normalizedName.length() > 100) {
            throw new IllegalArgumentException("Prompt name must be <= 100 characters");
        }

        if (promptRepository.existsByProjectIdAndNameIgnoreCase(projectId, normalizedName)) {
            throw new IllegalArgumentException("Prompt name already exists in this project");
        }

        Prompt prompt = new Prompt();
        prompt.setName(normalizedName);
        prompt.setContent(normalizedContent);
        prompt.setProjectId(projectId);

        return promptRepository.save(prompt);
    }

    public List<Prompt> getPromptsByProjectId(Long userId, Long projectId) {

        if (userId == null) {
            throw new IllegalArgumentException("Not authenticated");
        }
        if (projectId == null) {
            throw new IllegalArgumentException("Project id is required");
        }

        projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        return promptRepository.findByProjectIdOrderByCreatedAtAsc(projectId);
    }

    private String normalizeOneLine(String s) {
        if (s == null) return "";
        return s.trim().replaceAll("\\s+", " ");
    }

    private String normalizeContent(String s) {
        if (s == null) return "";
        return s.trim();
    }
}