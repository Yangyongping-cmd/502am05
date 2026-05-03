package com.zhisuan.workshop.service;

import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.User;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    Project createProject(Project project, User user, String templateType);

    Project createTeamProject(Project project, Team team, User founder, String templateType);

    Optional<Project> getProjectById(Long id);

    List<Project> getProjectsByUser(User user);

    List<Project> getProjectsByTeam(Team team);

    List<Project> getPublicProjects();

    List<Project> searchProjects(String keyword);

    Project updateProject(Project project);

    void deleteProject(Long id);

    Project updateStatus(Long projectId, String status);

    Project makePublic(Long projectId);

    Project makePrivate(Long projectId);

    Project incrementViewCount(Long projectId);

    Project incrementStarCount(Long projectId);

    Project forkProject(Long originalProjectId, User newOwner);
}
