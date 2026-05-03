package com.zhisuan.workshop.controller;

import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping("/{id}")
    public ResponseEntity<Project> getProject(@PathVariable Long id) {
        Optional<Project> projectOpt = projectService.getProjectById(id);
        if (projectOpt.isPresent()) {
            projectService.incrementViewCount(id);
            return ResponseEntity.ok(projectOpt.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/public")
    public ResponseEntity<List<Project>> getPublicProjects() {
        List<Project> projects = projectService.getPublicProjects();
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Project>> searchProjects(@RequestParam String keyword) {
        List<Project> projects = projectService.searchProjects(keyword);
        return ResponseEntity.ok(projects);
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Map<String, Object> request) {
        Project project = new Project();
        project.setName((String) request.get("name"));
        project.setDescription((String) request.get("description"));
        project.setTags((String) request.get("tags"));
        project.setTemplateType((String) request.get("templateType"));
        
        String templateType = (String) request.get("templateType");
        
        Long userId = ((Number) request.get("userId")).longValue();
        com.zhisuan.workshop.entity.User user = new com.zhisuan.workshop.entity.User();
        user.setId(userId);
        
        Project created = projectService.createProject(project, user, templateType);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id, @RequestBody Project project) {
        Optional<Project> existingOpt = projectService.getProjectById(id);
        if (existingOpt.isPresent()) {
            Project existing = existingOpt.get();
            existing.setName(project.getName());
            existing.setDescription(project.getDescription());
            existing.setTags(project.getTags());
            existing.setGithubUrl(project.getGithubUrl());
            return ResponseEntity.ok(projectService.updateProject(existing));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Project> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        Project updated = projectService.updateStatus(id, status);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/public")
    public ResponseEntity<Project> makePublic(@PathVariable Long id) {
        Project updated = projectService.makePublic(id);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/private")
    public ResponseEntity<Project> makePrivate(@PathVariable Long id) {
        Project updated = projectService.makePrivate(id);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/star")
    public ResponseEntity<Project> starProject(@PathVariable Long id) {
        Project updated = projectService.incrementStarCount(id);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/fork")
    public ResponseEntity<Project> forkProject(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        com.zhisuan.workshop.entity.User user = new com.zhisuan.workshop.entity.User();
        user.setId(userId);
        
        Project forked = projectService.forkProject(id, user);
        if (forked != null) {
            return ResponseEntity.ok(forked);
        }
        return ResponseEntity.notFound().build();
    }
}
