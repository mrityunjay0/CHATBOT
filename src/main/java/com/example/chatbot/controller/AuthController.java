package com.example.chatbot.controller;

import com.example.chatbot.auth.AuthResponse;
import com.example.chatbot.auth.LoginRequest;
import com.example.chatbot.auth.RegisterRequest;
import com.example.chatbot.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {

        authService.registerUser(registerRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of("message", "User registered successfully")
        );
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {

        String token = authService.login(loginRequest);
        return ResponseEntity.ok(new AuthResponse(token));
    }
}