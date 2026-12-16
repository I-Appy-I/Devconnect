package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Project;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ProjectService {

    List<ProjectResponseDTO> findAllProjects();

    Optional<ProjectResponseDTO> findProjectById(Long id);

    List<ProjectResponseDTO> findProjectsBySkill(String skill);

    List<ProjectResponseDTO> findProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO);

    ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO);

    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO);

    // Temporary bridges for unmodified starter controller until Step 6 controller migration
    List<Project> getAllProjects();

    Project getProjectById(Long id);

    List<Project> getProjectsBySkill(String skill);

    List<Project> getProjectsByDeveloperId(Long id);

    Project createProject(Project project);

    Project replaceProject(Long id, Project project);

    Project updateProject(Long id, Map<String, Object> updatedValues);
}
