package com.zhisuan.workshop.repository;

import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.ProjectFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectFileRepository extends JpaRepository<ProjectFile, Long> {

    List<ProjectFile> findByProject(Project project);

    List<ProjectFile> findByProjectAndParentId(Project project, Long parentId);

    Optional<ProjectFile> findByProjectAndPath(Project project, String path);

    void deleteByProject(Project project);
}
