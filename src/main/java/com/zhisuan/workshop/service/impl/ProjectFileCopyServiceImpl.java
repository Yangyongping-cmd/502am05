package com.zhisuan.workshop.service.impl;

import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.ProjectFile;
import com.zhisuan.workshop.repository.ProjectFileRepository;
import com.zhisuan.workshop.service.ProjectFileCopyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectFileCopyServiceImpl implements ProjectFileCopyService {

    @Autowired
    private ProjectFileRepository projectFileRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void copyProjectFiles(Project sourceProject, Project targetProject) {
        List<ProjectFile> sourceFiles = projectFileRepository.findByProject(sourceProject);
        
        for (ProjectFile sourceFile : sourceFiles) {
            ProjectFile targetFile = copyFile(sourceFile, targetProject);
            projectFileRepository.save(targetFile);
        }
    }

    private ProjectFile copyFile(ProjectFile source, Project targetProject) {
        ProjectFile target = new ProjectFile();
        target.setProject(targetProject);
        target.setPath(source.getPath());
        target.setName(source.getName());
        target.setContent(source.getContent());
        target.setDirectory(source.isDirectory());
        target.setFileType(source.getFileType());
        target.setParentId(source.getParentId());
        return target;
    }
}
