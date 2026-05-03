package com.zhisuan.workshop.mapper;

import com.zhisuan.workshop.dto.ProjectFileDTO;
import com.zhisuan.workshop.entity.ProjectFile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectFileMapper {

    @Mappings({
        @Mapping(target = "projectId", source = "project.id"),
        @Mapping(target = "directory", source = "directory")
    })
    ProjectFileDTO toDTO(ProjectFile file);

    List<ProjectFileDTO> toDTOList(List<ProjectFile> files);

    @Mappings({
        @Mapping(target = "project.id", source = "projectId"),
        @Mapping(target = "directory", source = "directory"),
        @Mapping(target = "project", ignore = true),
        @Mapping(target = "createdAt", ignore = true),
        @Mapping(target = "updatedAt", ignore = true)
    })
    ProjectFile toEntity(ProjectFileDTO dto);
}
