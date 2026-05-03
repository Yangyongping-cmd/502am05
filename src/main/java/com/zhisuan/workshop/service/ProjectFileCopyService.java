package com.zhisuan.workshop.service;

import com.zhisuan.workshop.entity.Project;

public interface ProjectFileCopyService {

    void copyProjectFiles(Project sourceProject, Project targetProject);
}
