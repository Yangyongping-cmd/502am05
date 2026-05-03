package com.zhisuan.workshop.controller;

import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.ProjectFile;
import com.zhisuan.workshop.service.IdeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ide")
public class IdeController {

    @Autowired
    private IdeService ideService;

    @GetMapping("/projects/{projectId}/files")
    public ResponseEntity<List<ProjectFile>> getProjectFiles(@PathVariable Long projectId) {
        Project project = new Project();
        project.setId(projectId);
        List<ProjectFile> files = ideService.getProjectFiles(project);
        return ResponseEntity.ok(files);
    }

    @GetMapping("/projects/{projectId}/files/tree")
    public ResponseEntity<List<ProjectFile>> getProjectFilesByParent(
            @PathVariable Long projectId,
            @RequestParam(required = false) Long parentId) {
        Project project = new Project();
        project.setId(projectId);
        List<ProjectFile> files = ideService.getProjectFilesByParent(project, parentId);
        return ResponseEntity.ok(files);
    }

    @PostMapping("/projects/{projectId}/files")
    public ResponseEntity<ProjectFile> createFile(
            @PathVariable Long projectId,
            @RequestBody Map<String, Object> request) {
        Project project = new Project();
        project.setId(projectId);
        
        String path = (String) request.get("path");
        String name = (String) request.get("name");
        String content = (String) request.getOrDefault("content", "");
        boolean isDirectory = (Boolean) request.getOrDefault("isDirectory", false);
        Long parentId = request.get("parentId") != null ? ((Number) request.get("parentId")).longValue() : null;
        
        ProjectFile file = ideService.createFile(project, path, name, content, isDirectory, parentId);
        return ResponseEntity.ok(file);
    }

    @PutMapping("/files/{fileId}")
    public ResponseEntity<ProjectFile> updateFile(
            @PathVariable Long fileId,
            @RequestBody Map<String, String> request) {
        String content = request.get("content");
        ProjectFile file = ideService.updateFile(fileId, content);
        if (file != null) {
            return ResponseEntity.ok(file);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/files/{fileId}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long fileId) {
        ideService.deleteFile(fileId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/projects/{projectId}/files/path")
    public ResponseEntity<ProjectFile> getFileByPath(
            @PathVariable Long projectId,
            @RequestParam String path) {
        Project project = new Project();
        project.setId(projectId);
        ProjectFile file = ideService.getFileByPath(project, path);
        if (file != null) {
            return ResponseEntity.ok(file);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/files/{fileId}/copy")
    public ResponseEntity<ProjectFile> copyFile(
            @PathVariable Long fileId,
            @RequestBody Map<String, String> request) {
        String newPath = request.get("newPath");
        ProjectFile file = ideService.copyFile(fileId, newPath);
        if (file != null) {
            return ResponseEntity.ok(file);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/files/{fileId}/move")
    public ResponseEntity<ProjectFile> moveFile(
            @PathVariable Long fileId,
            @RequestBody Map<String, Object> request) {
        Long newParentId = ((Number) request.get("newParentId")).longValue();
        ProjectFile file = ideService.moveFile(fileId, newParentId);
        if (file != null) {
            return ResponseEntity.ok(file);
        }
        return ResponseEntity.notFound().build();
    }
}
