package com.zhisuan.workshop.service.impl;

import com.zhisuan.workshop.common.enums.ProjectStatus;
import com.zhisuan.workshop.dto.ProjectCreateDTO;
import com.zhisuan.workshop.dto.ProjectDTO;
import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.User;
import com.zhisuan.workshop.mapper.ProjectMapper;
import com.zhisuan.workshop.repository.ProjectFileRepository;
import com.zhisuan.workshop.repository.ProjectRepository;
import com.zhisuan.workshop.service.IdeService;
import com.zhisuan.workshop.service.ProjectFileCopyService;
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

    @Autowired
    private ProjectFileCopyService fileCopyService;

    @Autowired
    private ProjectMapper projectMapper;

    @Override
    @Transactional
    public Project createProject(Project project, User user, String templateType) {
        return initializeAndSaveProject(project, user, null, templateType);
    }

    @Override
    @Transactional
    public Project createTeamProject(Project project, Team team, User founder, String templateType) {
        return initializeAndSaveProject(project, founder, team, templateType);
    }

    @Transactional
    public ProjectDTO createProjectDTO(ProjectCreateDTO createDTO) {
        Project project = projectMapper.toEntity(createDTO);
        User user = new User();
        user.setId(createDTO.getUserId());
        
        Team team = null;
        if (createDTO.getTeamId() != null) {
            team = new Team();
            team.setId(createDTO.getTeamId());
        }
        
        Project savedProject = initializeAndSaveProject(project, user, team, createDTO.getTemplateType());
        return projectMapper.toDTO(savedProject);
    }

    @Override
    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    public Optional<ProjectDTO> getProjectDTOById(Long id) {
        return projectRepository.findById(id)
                .map(projectMapper::toDTO);
    }

    @Override
    public List<Project> getProjectsByUser(User user) {
        return projectRepository.findByUser(user);
    }

    public List<ProjectDTO> getProjectDTOsByUser(User user) {
        List<Project> projects = projectRepository.findByUser(user);
        return projectMapper.toDTOList(projects);
    }

    @Override
    public List<Project> getProjectsByTeam(Team team) {
        return projectRepository.findByTeam(team);
    }

    public List<ProjectDTO> getProjectDTOsByTeam(Team team) {
        List<Project> projects = projectRepository.findByTeam(team);
        return projectMapper.toDTOList(projects);
    }

    @Override
    public List<Project> getPublicProjects() {
        return projectRepository.findByIsPublicTrue();
    }

    public List<ProjectDTO> getPublicProjectDTOs() {
        List<Project> projects = projectRepository.findByIsPublicTrue();
        return projectMapper.toDTOList(projects);
    }

    @Override
    public List<Project> searchProjects(String keyword) {
        return projectRepository.findByNameContainingIgnoreCase(keyword);
    }

    public List<ProjectDTO> searchProjectDTOs(String keyword) {
        List<Project> projects = projectRepository.findByNameContainingIgnoreCase(keyword);
        return projectMapper.toDTOList(projects);
    }

    @Override
    @Transactional
    public Project updateProject(Project project) {
        return projectRepository.save(project);
    }

    @Transactional
    public ProjectDTO updateProjectDTO(ProjectDTO projectDTO) {
        Optional<Project> existingOpt = projectRepository.findById(projectDTO.getId());
        if (existingOpt.isPresent()) {
            Project existing = existingOpt.get();
            existing.setName(projectDTO.getName());
            existing.setDescription(projectDTO.getDescription());
            existing.setTags(projectDTO.getTags());
            existing.setGithubUrl(projectDTO.getGithubUrl());
            Project saved = projectRepository.save(existing);
            return projectMapper.toDTO(saved);
        }
        return null;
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

    @Transactional
    public ProjectDTO updateStatusDTO(Long projectId, String status) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            project.setStatus(ProjectStatus.valueOf(status.toUpperCase()));
            Project saved = projectRepository.save(project);
            return projectMapper.toDTO(saved);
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

    @Transactional
    public ProjectDTO makePublicDTO(Long projectId) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            project.setPublic(true);
            Project saved = projectRepository.save(project);
            return projectMapper.toDTO(saved);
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

    @Transactional
    public ProjectDTO makePrivateDTO(Long projectId) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (projectOpt.isPresent()) {
            Project project = projectOpt.get();
            project.setPublic(false);
            Project saved = projectRepository.save(project);
            return projectMapper.toDTO(saved);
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
            Project forked = createForkedProject(original, newOwner);
            fileCopyService.copyProjectFiles(original, forked);
            return forked;
        }
        return null;
    }

    @Transactional
    public ProjectDTO forkProjectDTO(Long originalProjectId, User newOwner) {
        Optional<Project> originalOpt = projectRepository.findById(originalProjectId);
        if (originalOpt.isPresent()) {
            Project original = originalOpt.get();
            Project forked = createForkedProject(original, newOwner);
            fileCopyService.copyProjectFiles(original, forked);
            return projectMapper.toDTO(forked);
        }
        return null;
    }

    private Project initializeAndSaveProject(Project project, User user, Team team, String templateType) {
        project.setUser(user);
        project.setTeam(team);
        initializeDefaultFields(project);
        
        Project savedProject = projectRepository.save(project);
        
        if (templateType != null && !templateType.isEmpty()) {
            ideService.createTemplateFiles(savedProject, templateType);
        }
        
        return savedProject;
    }

    private void initializeDefaultFields(Project project) {
        if (project.getStatus() == null) {
            project.setStatus(ProjectStatus.DRAFT);
        }
        project.setPublic(false);
        if (project.getStarCount() == null || project.getStarCount() == 0) {
            project.setStarCount(0);
        }
        if (project.getViewCount() == null || project.getViewCount() == 0) {
            project.setViewCount(0);
        }
    }

    private Project createForkedProject(Project original, User newOwner) {
        Project forked = new Project();
        forked.setName(original.getName() + " (Fork)");
        forked.setDescription(original.getDescription());
        forked.setTags(original.getTags());
        forked.setTemplateType(original.getTemplateType());
        forked.setUser(newOwner);
        
        initializeDefaultFields(forked);
        
        return projectRepository.save(forked);
    }
}
