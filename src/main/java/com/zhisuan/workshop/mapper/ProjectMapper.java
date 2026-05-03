package com.zhisuan.workshop.mapper;

import com.zhisuan.workshop.dto.ProjectCreateDTO;
import com.zhisuan.workshop.dto.ProjectDTO;
import com.zhisuan.workshop.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    @Mappings({
        @Mapping(target = "userId", source = "user.id"),
        @Mapping(target = "username", source = "user.username"),
        @Mapping(target = "teamId", source = "team.id"),
        @Mapping(target = "teamName", source = "team.name"),
        @Mapping(target = "public", source = "public")
    })
    ProjectDTO toDTO(Project project);

    List<ProjectDTO> toDTOList(List<Project> projects);

    @Mappings({
        @Mapping(target = "user.id", source = "userId"),
        @Mapping(target = "team.id", source = "teamId"),
        @Mapping(target = "status", ignore = true),
        @Mapping(target = "public", ignore = true),
        @Mapping(target = "starCount", ignore = true),
        @Mapping(target = "viewCount", ignore = true),
        @Mapping(target = "createdAt", ignore = true),
        @Mapping(target = "updatedAt", ignore = true),
        @Mapping(target = "files", ignore = true),
        @Mapping(target = "assignedMentor", ignore = true)
    })
    Project toEntity(ProjectCreateDTO dto);

    @Mappings({
        @Mapping(target = "user", ignore = true),
        @Mapping(target = "team", ignore = true),
        @Mapping(target = "status", ignore = true),
        @Mapping(target = "public", ignore = true),
        @Mapping(target = "starCount", ignore = true),
        @Mapping(target = "viewCount", ignore = true),
        @Mapping(target = "createdAt", ignore = true),
        @Mapping(target = "updatedAt", ignore = true),
        @Mapping(target = "files", ignore = true),
        @Mapping(target = "assignedMentor", ignore = true)
    })
    Project toEntity(ProjectDTO dto);
}
