package com.zhisuan.workshop.service;

import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.ProjectFile;

import java.util.List;

public interface IdeService {

    List<ProjectFile> getProjectFiles(Project project);

    List<ProjectFile> getProjectFilesByParent(Project project, Long parentId);

    ProjectFile createFile(Project project, String path, String name, String content, boolean isDirectory, Long parentId);

    ProjectFile updateFile(Long fileId, String content);

    void deleteFile(Long fileId);

    ProjectFile getFileByPath(Project project, String path);

    ProjectFile copyFile(Long fileId, String newPath);

    ProjectFile moveFile(Long fileId, Long newParentId);

    void createTemplateFiles(Project project, String templateType);
}
