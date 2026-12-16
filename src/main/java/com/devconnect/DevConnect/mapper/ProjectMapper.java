package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles mapping between Project JPA entities and Project DTOs.
 */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public ProjectResponseDTO toResponseDTO(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setGithubUrl(project.getGithubUrl());

        if (project.getTechStack() != null) {
            response.setTechStack(
                    project.getTechStack().stream()
                            .map(Skill::getName)
                            .sorted()
                            .toList()
            );
        } else {
            response.setTechStack(List.of());
        }

        response.setOwner(developerMapper.toSummaryDTO(project.getOwner()));

        if (project.getMembers() != null) {
            List<ProjectMemberSummaryDTO> memberSummaries = project.getMembers().stream()
                    .map(member -> new ProjectMemberSummaryDTO(
                            member.getDeveloper().getDeveloperId(),
                            member.getDeveloper().getName(),
                            member.getRole(),
                            member.getJoinedAt()
                    ))
                    .toList();
            response.setMembers(memberSummaries);
            response.setMemberCount(memberSummaries.size());
        } else {
            response.setMembers(List.of());
            response.setMemberCount(0);
        }

        response.setCreatedAt(project.getCreatedAt());
        return response;
    }

    public Project toNewEntity(CreateProjectRequestDTO dto, Developer owner, List<Skill> resolvedTechStack) {
        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setGithubUrl(dto.getGithubUrl());
        project.setOwner(owner);
        replaceTechStack(project, resolvedTechStack);
        return project;
    }

    public void applyFullUpdate(Project existing, UpdateProjectRequestDTO dto, Developer owner, List<Skill> resolvedTechStack) {
        existing.setProjectTitle(dto.getProjectTitle());
        existing.setDescription(dto.getDescription());
        existing.setGithubUrl(dto.getGithubUrl());
        existing.setOwner(owner);
        replaceTechStack(existing, resolvedTechStack);
    }

    public void replaceTechStack(Project project, List<Skill> resolvedTechStack) {
        List<Skill> safeTechStack = resolvedTechStack == null ? List.of() : resolvedTechStack;
        if (project.getTechStack() == null) {
            project.setTechStack(new ArrayList<>(safeTechStack));
        } else {
            project.getTechStack().clear();
            project.getTechStack().addAll(safeTechStack);
        }
    }
}
