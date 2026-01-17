package com.example.chatbot.service;

import com.example.chatbot.auth.LoginRequest;
import com.example.chatbot.auth.RegisterRequest;
import com.example.chatbot.entity.User;
import com.example.chatbot.exception.ConflictException;
import com.example.chatbot.exception.UnauthorizedException;
import com.example.chatbot.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public void registerUser(RegisterRequest request) {
        if (request == null) throw new IllegalArgumentException("Request body is required");

        String email = safeTrimLower(request.getEmail());
        String password = safeTrim(request.getPassword());

        if (email.isEmpty()) throw new IllegalArgumentException("Email is required");
        if (password.isEmpty()) throw new IllegalArgumentException("Password is required");
        if (password.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters");

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
    }

    public String login(LoginRequest loginRequest) {
        if (loginRequest == null) throw new IllegalArgumentException("Request body is required");

        String email = safeTrimLower(loginRequest.getEmail());
        String password = safeTrim(loginRequest.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            throw new UnauthorizedException("Invalid email or password");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return jwtService.generateToken(user.getId(), user.getEmail());
    }

    private String safeTrimLower(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }
}