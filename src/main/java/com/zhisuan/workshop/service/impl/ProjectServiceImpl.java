package com.zhisuan.workshop.service.impl;

import com.zhisuan.workshop.common.enums.ProjectStatus;
import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.ProjectFile;
import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.User;
import com.zhisuan.workshop.repository.ProjectFileRepository;
import com.zhisuan.workshop.repository.ProjectRepository;
import com.zhisuan.workshop.service.IdeService;
import com.zhisuan.workshop.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectFileRepository projectFileRepository;

    @Autowired
    private IdeService ideService;

    @Override
    @Transactional
    public Project createProject(Project project, User user, String templateType) {
        project.setUser(user);
        project.setStatus(ProjectStatus.DRAFT);
        project.setPublic(false);
        project.setStarCount(0);
        project.setViewCount(0);
        
        Project savedProject = projectRepository.save(project);
        
        if (templateType != null && !templateType.isEmpty()) {
            ideService.createTemplateFiles(savedProject, templateType);
        }
        
        return savedProject;
    }

    @Override
    @Transactional
    public Project createTeamProject(Project project, Team team, User founder, String templateType) {
        project.setUser(founder);
        project.setTeam(team);
        project.setStatus(ProjectStatus.DRAFT);
        project.setPublic(false);
        project.setStarCount(0);
        project.setViewCount(0);
        
        Project savedProject = projectRepository.save(project);
        
        if (templateType != null && !templateType.isEmpty()) {
            ideService.createTemplateFiles(savedProject, templateType);
        }
        
        return savedProject;
    }

    @Override
    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    @Override
    public List<Project> getProjectsByUser(User user) {
        return projectRepository.findByUser(user);
    }

    @Override
    public List<Project> getProjectsByTeam(Team team) {
        return projectRepository.findByTeam(team);
    }

    @Override
    public List<Project> getPublicProjects() {
        return projectRepository.findByIsPublicTrue();
    }

    @Override
    public List<Project> searchProjects(String keyword) {
        return projectRepository.findByNameContainingIgnoreCase(keyword);
    }

    @Override
    @Transactional
    public Project updateProject(Project project) {
        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        Optional<Project> projectOpt = projectRepository.findById(id);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            projectFileRepository.deleteByProject(project);
            projectRepository.delete(project);
        }
    }

    @Override
    @Transactional
    public Project updateStatus(Long projectId, String status) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            project.setStatus(ProjectStatus.valueOf(status.toUpperCase()));
            return projectRepository.save(project);
        }
        return null;
    }

    @Override
    @Transactional
    public Project makePublic(Long projectId) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            project.setPublic(true);
            return projectRepository.save(project);
        }
        return null;
    }

    @Override
    @Transactional
    public Project makePrivate(Long projectId) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            project.setPublic(false);
            return projectRepository.save(project);
        }
        return null;
    }

    @Override
    @Transactional
    public Project incrementViewCount(Long projectId) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            project.setViewCount(project.getViewCount() + 1);
            return projectRepository.save(project);
        }
        return null;
    }

    @Override
    @Transactional
    public Project incrementStarCount(Long projectId) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            project.setStarCount(project.getStarCount() + 1);
            return projectRepository.save(project);
        }
        return null;
    }

    @Override
    @Transactional
    public Project forkProject(Long originalProjectId, User newOwner) {
        Optional<Project> originalOpt = projectRepository.findById(originalProjectId);
        if (originalOpt.isPresent()) {
            Project original = originalOpt.get();
            
            Project forked = new Project();
            forked.setName(original.getName() + " (Fork)");
            forked.setDescription(original.getDescription());
            forked.setTags(original.getTags());
            forked.setTemplateType(original.getTemplateType());
            forked.setUser(newOwner);
            forked.setStatus(ProjectStatus.DRAFT);
            forked.setPublic(false);
            forked.setStarCount(0);
            forked.setViewCount(0);
            
            Project savedForked = projectRepository.save(forked);
            
            List<ProjectFile> originalFiles = projectFileRepository.findByProject(original);
            for (ProjectFile originalFile : originalFiles) {
                ProjectFile newFile = new ProjectFile();
                newFile.setProject(savedForked);
                newFile.setPath(originalFile.getPath());
                newFile.setName(originalFile.getName());
                newFile.setContent(originalFile.getContent());
                newFile.setDirectory(originalFile.isDirectory());
                newFile.setFileType(originalFile.getFileType());
                newFile.setParentId(originalFile.getParentId());
                projectFileRepository.save(newFile);
            }
            
            return savedForked;
        }
        return null;
    }
}
