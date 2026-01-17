package com.example.chatbot.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {

    @GetMapping("/me")
    public MeResponse me(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return new MeResponse(userId);
    }

    public record MeResponse(Long userId) {}
}
