package com.zhisuan.workshop.repository;

import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByUser(User user);

    List<Project> findByTeam(Team team);

    List<Project> findByUserOrTeam(User user, Team team);

    List<Project> findByIsPublicTrue();

    List<Project> findByNameContainingIgnoreCase(String name);
}
