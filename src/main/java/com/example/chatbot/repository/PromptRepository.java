package com.example.chatbot.repository;

import com.example.chatbot.entity.Prompt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromptRepository extends JpaRepository<Prompt, Long> {
    List<Prompt> findByProjectIdOrderByCreatedAtAsc(Long projectId);
    boolean existsByProjectIdAndNameIgnoreCase(Long projectId, String name);
}
