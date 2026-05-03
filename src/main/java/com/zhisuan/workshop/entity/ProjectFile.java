package com.zhisuan.workshop.entity;

import javax.persistence.*;

@Entity
@Table(name = "project_files")
public class ProjectFile extends BaseEntity {

    @Column(nullable = false)
    private String path;

    @Column(nullable = false)
    private String name;

    @Column(name = "file_type")
    private String fileType;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_directory")
    private boolean isDirectory = false;

    @Column(name = "parent_id")
    private Long parentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isDirectory() {
        return isDirectory;
    }

    public void setDirectory(boolean directory) {
        isDirectory = directory;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }
}
