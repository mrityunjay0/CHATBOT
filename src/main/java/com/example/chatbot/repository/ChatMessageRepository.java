package com.example.chatbot.repository;

import com.example.chatbot.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByProjectIdAndUserIdOrderByCreatedAtAsc(Long projectId, Long userId);

    long deleteByProjectIdAndUserId(Long projectId, Long userId);
    long countByProjectIdAndUserId(Long projectId, Long userId);
}