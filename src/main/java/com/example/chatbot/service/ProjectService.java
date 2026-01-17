package com.example.chatbot.service;

import com.example.chatbot.entity.Project;
import com.example.chatbot.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public Project createProject(Long userId, String name) {

        if (userId == null) {
            throw new IllegalArgumentException("Not authenticated");
        }

        String normalizedName = normalizeName(name);
        if (normalizedName.isEmpty()) {
            throw new IllegalArgumentException("Project name cannot be empty");
        }

        if (projectRepository.existsByUserIdAndNameIgnoreCase(userId, normalizedName)) {
            throw new IllegalArgumentException("Project name already exists");
        }

        Project project = new Project();
        project.setName(normalizedName);
        project.setUserId(userId);

        return projectRepository.save(project);
    }

    public List<Project> getProjectsByUserId(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("Not authenticated");
        }

        return projectRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Project getProjectByIdAndUserId(Long projectId, Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("Not authenticated");
        }
        if (projectId == null) {
            throw new IllegalArgumentException("Project id is required");
        }

        return projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));
    }

    private String normalizeName(String name) {
        if (name == null) return "";
        return name.trim().replaceAll("\\s+", " ");
    }
}