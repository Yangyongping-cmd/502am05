package com.zhisuan.workshop.controller;

import com.zhisuan.workshop.dto.ProjectCreateDTO;
import com.zhisuan.workshop.dto.ProjectDTO;
import com.zhisuan.workshop.entity.User;
import com.zhisuan.workshop.mapper.ProjectMapper;
import com.zhisuan.workshop.service.ProjectService;
import com.zhisuan.workshop.service.impl.ProjectServiceImpl;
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

    @Autowired
    private ProjectServiceImpl projectServiceImpl;

    @Autowired
    private ProjectMapper projectMapper;

    @GetMapping("/{id}")
    public ResponseEntity<ProjectDTO> getProject(@PathVariable Long id) {
        Optional<ProjectDTO> projectOpt = projectServiceImpl.getProjectDTOById(id);
        if (projectOpt.isPresent()) {
            projectService.incrementViewCount(id);
            return ResponseEntity.ok(projectOpt.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/public")
    public ResponseEntity<List<ProjectDTO>> getPublicProjects() {
        List<ProjectDTO> projects = projectServiceImpl.getPublicProjectDTOs();
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectDTO>> searchProjects(@RequestParam String keyword) {
        List<ProjectDTO> projects = projectServiceImpl.searchProjectDTOs(keyword);
        return ResponseEntity.ok(projects);
    }

    @PostMapping
    public ResponseEntity<ProjectDTO> createProject(@RequestBody ProjectCreateDTO createDTO) {
        ProjectDTO created = projectServiceImpl.createProjectDTO(createDTO);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectDTO> updateProject(@PathVariable Long id, @RequestBody ProjectDTO projectDTO) {
        projectDTO.setId(id);
        ProjectDTO updated = projectServiceImpl.updateProjectDTO(projectDTO);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ProjectDTO> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        ProjectDTO updated = projectServiceImpl.updateStatusDTO(id, status);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/public")
    public ResponseEntity<ProjectDTO> makePublic(@PathVariable Long id) {
        ProjectDTO updated = projectServiceImpl.makePublicDTO(id);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/private")
    public ResponseEntity<ProjectDTO> makePrivate(@PathVariable Long id) {
        ProjectDTO updated = projectServiceImpl.makePrivateDTO(id);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/star")
    public ResponseEntity<ProjectDTO> starProject(@PathVariable Long id) {
        projectService.incrementStarCount(id);
        return projectServiceImpl.getProjectDTOById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/fork")
    public ResponseEntity<ProjectDTO> forkProject(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        User user = new User();
        user.setId(userId);
        
        ProjectDTO forked = projectServiceImpl.forkProjectDTO(id, user);
        if (forked != null) {
            return ResponseEntity.ok(forked);
        }
        return ResponseEntity.notFound().build();
    }
}
