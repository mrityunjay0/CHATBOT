package com.example.chatbot.service;

import com.example.chatbot.entity.ChatMessage;
import com.example.chatbot.entity.Prompt;
import com.example.chatbot.exception.UnauthorizedException;
import com.example.chatbot.repository.ChatMessageRepository;
import com.example.chatbot.repository.ProjectRepository;
import com.example.chatbot.repository.PromptRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class ChatService {

    private final RestClient restClient; // OpenRouter RestClient bean
    private final ProjectRepository projectRepository;
    private final PromptRepository promptRepository;
    private final ChatMessageRepository chatMessageRepository;

    @Value("${openrouter.model}")
    private String model;

    public ChatService(RestClient restClient,
                       ProjectRepository projectRepository,
                       PromptRepository promptRepository,
                       ChatMessageRepository chatMessageRepository) {
        this.restClient = restClient;
        this.projectRepository = projectRepository;
        this.promptRepository = promptRepository;
        this.chatMessageRepository = chatMessageRepository;
    }

    public String chat(Long userId, Long projectId, String userMessage) {

        // Basic auth sanity (should not happen if security is correct, but still)
        if (userId == null) throw new UnauthorizedException("Not authenticated");

        projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        String msg = safeTrim(userMessage);
        if (msg.isEmpty()) throw new IllegalArgumentException("User message cannot be empty");

        // Save user message
        saveMessage(userId, projectId, "user", msg);

        // Build OpenRouter messages
        List<Map<String, Object>> messages = new ArrayList<>();

        // System prompts
        List<Prompt> prompts = promptRepository.findByProjectIdOrderByCreatedAtAsc(projectId);
        for (Prompt p : prompts) {
            String pText = safeTrim(p.getContent());
            if (!pText.isEmpty()) {
                messages.add(Map.of("role", "system", "content", pText));
            }
        }

        // Last N chat history (excluding system)
        List<ChatMessage> history = chatMessageRepository
                .findByProjectIdAndUserIdOrderByCreatedAtAsc(projectId, userId);

        int start = Math.max(0, history.size() - 20);
        for (int i = start; i < history.size(); i++) {
            ChatMessage m = history.get(i);
            if (m == null) continue;

            String role = safeTrim(m.getRole());
            String content = safeTrim(m.getContent());

            if (role.isEmpty() || content.isEmpty()) continue;
            if ("system".equals(role)) continue;

            messages.add(Map.of("role", role, "content", content));
        }

        Map<String, Object> reqBody = new HashMap<>();
        reqBody.put("model", model);
        reqBody.put("messages", messages);
        reqBody.put("temperature", 0.7);

        try {
            Map<?, ?> resp = restClient.post()
                    .uri("/chat/completions")
                    .body(reqBody)
                    .retrieve()
                    .body(Map.class);

            String reply = extractAssistantText(resp);
            if (reply.isBlank()) reply = "(No text)";

            saveMessage(userId, projectId, "assistant", reply);
            return reply;

        } catch (HttpClientErrorException.NotFound e) {
            String reply = "Model not available on OpenRouter. Change openrouter.model to a valid one.";
            saveMessage(userId, projectId, "assistant", reply);
            return reply;

        } catch (HttpClientErrorException.Unauthorized e) {
            String reply = "OpenRouter authentication failed (401). Check openrouter.apiKey.";
            saveMessage(userId, projectId, "assistant", reply);
            throw new UnauthorizedException(reply);

        } catch (HttpClientErrorException.TooManyRequests e) {
            String reply = "Rate limited by OpenRouter (429). Try again after some time.";
            saveMessage(userId, projectId, "assistant", reply);
            return reply;

        } catch (HttpClientErrorException e) {
            String reply = "OpenRouter request failed (" + e.getStatusCode() + ").";
            saveMessage(userId, projectId, "assistant", reply);
            return reply;

        } catch (ResourceAccessException e) {
            String reply = "LLM service unreachable or timed out. Please try again.";
            saveMessage(userId, projectId, "assistant", reply);
            return reply;

        } catch (Exception e) {
            String reply = "Something went wrong while generating response.";
            saveMessage(userId, projectId, "assistant", reply);
            return reply;
        }
    }

    private void saveMessage(Long userId, Long projectId, String role, String content) {
        String r = safeTrim(role);
        String c = safeTrim(content);
        if (r.isEmpty() || c.isEmpty()) return;

        ChatMessage m = new ChatMessage();
        m.setUserId(userId);
        m.setProjectId(projectId);
        m.setRole(r);
        m.setContent(c);
        chatMessageRepository.save(m);
    }

    @SuppressWarnings("unchecked")
    private String extractAssistantText(Map<?, ?> resp) {
        if (resp == null) return "";

        Object choicesObj = resp.get("choices");
        if (!(choicesObj instanceof List<?> choices) || choices.isEmpty()) return "";

        Object first = choices.get(0);
        if (!(first instanceof Map<?, ?> firstMap)) return "";

        Object messageObj = firstMap.get("message");
        if (!(messageObj instanceof Map<?, ?> msgMap)) return "";

        Object content = msgMap.get("content");
        return (content instanceof String s) ? s.trim() : "";
    }

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }
}