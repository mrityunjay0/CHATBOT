package com.example.chatbot.controller;

import com.example.chatbot.entity.Project;
import com.example.chatbot.service.ProjectService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    public static class CreateProjectRequest {
        @NotBlank(message = "Project name cannot be empty")
        public String name;
    }

    @PostMapping(value="/create", consumes="application/json")
    public ResponseEntity<Project> createProject(Authentication authentication,
                                                 @Valid @RequestBody CreateProjectRequest request) {
        Long userId = getUserId(authentication);
        Project created = projectService.createProject(userId, request.name.trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<Project>> getAllProjects(Authentication authentication) {
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(projectService.getProjectsByUserId(userId));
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